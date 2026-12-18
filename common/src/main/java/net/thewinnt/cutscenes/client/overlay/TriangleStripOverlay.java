package net.thewinnt.cutscenes.client.overlay;

import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.profiling.Profiler;
import net.thewinnt.cutscenes.client.Overlay;
import net.thewinnt.cutscenes.effect.configuration.TriangleStripConfiguration;
import net.thewinnt.cutscenes.mixin.GuiGraphicsAccessor;
import net.thewinnt.cutscenes.mixin.RenderPipelinesAccessor;
import net.thewinnt.cutscenes.util.TimeProvider;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;

import java.util.Arrays;

public class TriangleStripOverlay implements Overlay {
    public static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelinesAccessor.guiSnippet())
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
        .withCull(false)
        .withLocation(Identifier.parse("cutscenes:pipeline/triangle_strip"))
        .build();
    private final TriangleStripConfiguration config;

    public TriangleStripOverlay(TriangleStripConfiguration config) {
        this.config = config;
    }

    @Override
    public void render(Minecraft minecraft, GuiGraphicsExtractor graphics, int width, int height, Object config) {
        TimeProvider time = (TimeProvider) config;
        ((GuiGraphicsAccessor) graphics).guiRenderState().addGuiElement(new GuiElementRenderState() {
            final TriangleStripConfiguration config = TriangleStripOverlay.this.config;

            @Override
            public void buildVertices(VertexConsumer consumer) {
                Profiler.get().push("cutscenes:triangle_strip");
                double t = time.getProgress();
                Matrix3x2fStack stack = graphics.pose();
                Vertex[] vertices = Arrays.stream(this.config.vertices()).map(i -> new Vertex(
                    i.x().get(t, width),
                    i.y().get(t, height),
                    i.color().toARGB(t)
                )).toArray(Vertex[]::new);
                stack.pushMatrix();
                for (Vertex i : vertices) {
                    consumer.addVertexWith2DPose(stack, i.x, i.y).setColor(i.color);
                }
//                for (int i = 0; i < vertices.length - 2; i += 1) {
//                    consumer.addVertexWith2DPose(stack, vertices[i].x, vertices[i].y).setColor(vertices[i].color);
//                    consumer.addVertexWith2DPose(stack, vertices[i + 1].x, vertices[i + 1].y).setColor(vertices[i + 1].color);
//                    consumer.addVertexWith2DPose(stack, vertices[i + 2].x, vertices[i + 2].y).setColor(vertices[i + 2].color);
//                    consumer.addVertexWith2DPose(stack, vertices[i + 2].x, vertices[i + 2].y).setColor(vertices[i + 2].color);
//                }
                stack.popMatrix();
                Profiler.get().pop();
            }

            @Override
            public RenderPipeline pipeline() {
                return PIPELINE;
            }

            @Override
            public TextureSetup textureSetup() {
                return TextureSetup.noTexture();
            }

            @Override
            public @Nullable ScreenRectangle scissorArea() {
                return new ScreenRectangle(0, 0, width, height).transformMaxBounds(graphics.pose());
            }

            @Override
            public @Nullable ScreenRectangle bounds() {
                return scissorArea();
            }
        });
    }

    private record Vertex(float x, float y, int color) {}
}
