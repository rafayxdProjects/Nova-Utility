
package dev.nova.client;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

public class StorageESPModule extends NovaModule {

    private static final RenderPipeline PIPELINE =
        RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                .withLocation(
                    Identifier.fromNamespaceAndPath(
                        "nova-hack",
                        "pipeline/storage_esp"
                    )
                )
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .build()
        );

    private static final ByteBufferBuilder ALLOCATOR =
        new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE);

    private static final Vector4f COLOR =
        new Vector4f(1f, 1f, 1f, 1f);

    private static final Vector3f OFFSET = new Vector3f();
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();

    private final List<BlockPos> chests = new ArrayList<>();

    private MappableRingBuffer vertexBuffer;
    private int scanTicks;

    public StorageESPModule() {
        super("Storage ESP", "Highlights chests through walls", Category.RENDER);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.level == null || client.player == null) {
                chests.clear();
                return;
            }

            if (++scanTicks >= 5) {
                scanTicks = 0;
                scanChests(client);
            }
        });

        WorldRenderEvents.BEFORE_TRANSLUCENT.register(this::render);
    }

    private void scanChests(Minecraft mc) {
        chests.clear();

        BlockPos center = mc.player.blockPosition();

        for (int x = -16; x <= 16; x++) {
            for (int y = -8; y <= 8; y++) {
                for (int z = -16; z <= 16; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    var state = mc.level.getBlockState(pos);

                    if (state.is(Blocks.CHEST)
                            || state.is(Blocks.TRAPPED_CHEST)
                            || state.is(Blocks.ENDER_CHEST)) {
                        chests.add(pos.immutable());
                    }
                }
            }
        }
    }

    private void render(WorldRenderContext context) {
        if (!isEnabled() || chests.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        PoseStack matrices = context.matrices();
        Vec3 camera = context.worldState().cameraRenderState.pos;

        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);

        BufferBuilder buffer = new BufferBuilder(
            ALLOCATOR,
            PIPELINE.getVertexFormatMode(),
            PIPELINE.getVertexFormat()
        );

        Matrix4fc matrix = matrices.last().pose();

        for (BlockPos pos : chests) {
            float x = pos.getX();
            float y = pos.getY();
            float z = pos.getZ();

            // Subtle yellow fill
            addCuboid(
                buffer, matrix,
                x, y, z,
                x + 1, y + 1, z + 1,
                1f, 0.85f, 0.05f, 0.18f
            );

            // Bright yellow outline
            addOutline(buffer, matrix, x, y, z);
        }

        matrices.popPose();

        MeshData mesh = buffer.build();
        if (mesh == null) return;

        draw(mesh, mc);
    }

    private void addOutline(
        BufferBuilder buffer,
        Matrix4fc matrix,
        float x,
        float y,
        float z
    ) {
        float t = 0.035f;
        float r = 1f;
        float g = 0.9f;
        float b = 0.05f;

        // Four vertical edges
        addCuboid(buffer, matrix,
            x - t / 2, y, z - t / 2,
            x + t / 2, y + 1, z + t / 2,
            r, g, b, 1f);

        addCuboid(buffer, matrix,
            x + 1 - t / 2, y, z - t / 2,
            x + 1 + t / 2, y + 1, z + t / 2,
            r, g, b, 1f);

        addCuboid(buffer, matrix,
            x - t / 2, y, z + 1 - t / 2,
            x + t / 2, y + 1, z + 1 + t / 2,
            r, g, b, 1f);

        addCuboid(buffer, matrix,
            x + 1 - t / 2, y, z + 1 - t / 2,
            x + 1 + t / 2, y + 1, z + 1 + t / 2,
            r, g, b, 1f);

        // Top edges
        addCuboid(buffer, matrix,
            x, y + 1 - t / 2, z - t / 2,
            x + 1, y + 1 + t / 2, z + t / 2,
            r, g, b, 1f);

        addCuboid(buffer, matrix,
            x, y + 1 - t / 2, z + 1 - t / 2,
            x + 1, y + 1 + t / 2, z + 1 + t / 2,
            r, g, b, 1f);

        addCuboid(buffer, matrix,
            x - t / 2, y + 1 - t / 2, z,
            x + t / 2, y + 1 + t / 2, z + 1,
            r, g, b, 1f);

        addCuboid(buffer, matrix,
            x + 1 - t / 2, y + 1 - t / 2, z,
            x + 1 + t / 2, y + 1 + t / 2, z + 1,
            r, g, b, 1f);

        // Bottom edges
        addCuboid(buffer, matrix,
            x, y - t / 2, z - t / 2,
            x + 1, y + t / 2, z + t / 2,
            r, g, b, 1f);

        addCuboid(buffer, matrix,
            x, y - t / 2, z + 1 - t / 2,
            x + 1, y + t / 2, z + 1 + t / 2,
            r, g, b, 1f);

        addCuboid(buffer, matrix,
            x - t / 2, y - t / 2, z,
            x + t / 2, y + t / 2, z + 1,
            r, g, b, 1f);

        addCuboid(buffer, matrix,
            x + 1 - t / 2, y - t / 2, z,
            x + 1 + t / 2, y + t / 2, z + 1,
            r, g, b, 1f);
    }

    private void addCuboid(
        BufferBuilder buffer,
        Matrix4fc matrix,
        float minX, float minY, float minZ,
        float maxX, float maxY, float maxZ,
        float r, float g, float b, float a
    ) {
        // Front
        quad(buffer, matrix,
            minX, minY, maxZ,
            maxX, minY, maxZ,
            maxX, maxY, maxZ,
            minX, maxY, maxZ, r, g, b, a);

        // Back
        quad(buffer, matrix,
            maxX, minY, minZ,
            minX, minY, minZ,
            minX, maxY, minZ,
            maxX, maxY, minZ, r, g, b, a);

        // Left
        quad(buffer, matrix,
            minX, minY, minZ,
            minX, minY, maxZ,
            minX, maxY, maxZ,
            minX, maxY, minZ, r, g, b, a);

        // Right
        quad(buffer, matrix,
            maxX, minY, maxZ,
            maxX, minY, minZ,
            maxX, maxY, minZ,
            maxX, maxY, maxZ, r, g, b, a);

        // Top
        quad(buffer, matrix,
            minX, maxY, maxZ,
            maxX, maxY, maxZ,
            maxX, maxY, minZ,
            minX, maxY, minZ, r, g, b, a);

        // Bottom
        quad(buffer, matrix,
            minX, minY, minZ,
            maxX, minY, minZ,
            maxX, minY, maxZ,
            minX, minY, maxZ, r, g, b, a);
    }

    private void quad(
        BufferBuilder buffer,
        Matrix4fc matrix,
        float x1, float y1, float z1,
        float x2, float y2, float z2,
        float x3, float y3, float z3,
        float x4, float y4, float z4,
        float r, float g, float b, float a
    ) {
        vertex(buffer, matrix, x1, y1, z1, r, g, b, a);
        vertex(buffer, matrix, x2, y2, z2, r, g, b, a);
        vertex(buffer, matrix, x3, y3, z3, r, g, b, a);
        vertex(buffer, matrix, x4, y4, z4, r, g, b, a);
    }

    private void vertex(
        BufferBuilder buffer,
        Matrix4fc matrix,
        float x, float y, float z,
        float r, float g, float b, float a
    ) {
        buffer.addVertex(matrix, x, y, z).setColor(r, g, b, a);
    }

    private void draw(MeshData mesh, Minecraft mc) {
        MeshData.DrawState state = mesh.drawState();
        VertexFormat format = state.format();

        int size = state.vertexCount() * format.getVertexSize();

        if (vertexBuffer == null || vertexBuffer.size() < size) {
            if (vertexBuffer != null) vertexBuffer.close();

            vertexBuffer = new MappableRingBuffer(
                () -> "Nova Storage ESP",
                GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE,
                size
            );
        }

        var encoder = RenderSystem.getDevice().createCommandEncoder();

        try (var mapped = encoder.mapBuffer(
            vertexBuffer.currentBuffer().slice(
                0,
                mesh.vertexBuffer().remaining()
            ),
            false,
            true
        )) {
            MemoryUtil.memCopy(mesh.vertexBuffer(), mapped.data());
        }

        GpuBuffer vertices = vertexBuffer.currentBuffer();

        mesh.sortQuads(
            ALLOCATOR,
            RenderSystem.getProjectionType().vertexSorting()
        );

        GpuBuffer indices =
            PIPELINE.getVertexFormat().uploadImmediateIndexBuffer(
                mesh.indexBuffer()
            );

        GpuBufferSlice transforms =
            RenderSystem.getDynamicUniforms().writeTransform(
                RenderSystem.getModelViewMatrix(),
                COLOR,
                OFFSET,
                TEXTURE_MATRIX
            );

        try (RenderPass pass = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(
                () -> "Nova Storage ESP",
                mc.getMainRenderTarget().getColorTextureView(),
                OptionalInt.empty(),
                mc.getMainRenderTarget().getDepthTextureView(),
                OptionalDouble.empty()
            )) {

            pass.setPipeline(PIPELINE);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.setVertexBuffer(0, vertices);
            pass.setIndexBuffer(indices, state.indexType());

            pass.drawIndexed(0, 0, state.indexCount(), 1);
        }

        mesh.close();
        vertexBuffer.rotate();
    }

    @Override
    protected void onDisable() {
        chests.clear();
    }
}
