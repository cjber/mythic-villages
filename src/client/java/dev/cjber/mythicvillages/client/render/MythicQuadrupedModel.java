package dev.cjber.mythicvillages.client.render;

import dev.cjber.mythicvillages.entity.AbstractMythicCreature;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Shared four-legged model for the Fenrir, Sphinx and Kitsune, with variant extras. */
public class MythicQuadrupedModel<T extends AbstractMythicCreature> extends HierarchicalModel<T> {
  public enum Variant {
    FENRIR,
    SPHINX,
    KITSUNE
  }

  private final ModelPart root;
  private final ModelPart head;
  private final ModelPart rightFrontLeg;
  private final ModelPart leftFrontLeg;
  private final ModelPart rightBackLeg;
  private final ModelPart leftBackLeg;
  private final ModelPart tail;

  public MythicQuadrupedModel(Variant variant) {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition parts = mesh.getRoot();

    float bodyWidth = variant == Variant.SPHINX ? 12.0f : 10.0f;
    float bodyHeight = variant == Variant.SPHINX ? 9.0f : 8.0f;
    float bodyLength = variant == Variant.SPHINX ? 18.0f : 16.0f;
    parts.addOrReplaceChild(
        "body",
        CubeListBuilder.create()
            .texOffs(32, 8)
            .addBox(
                -bodyWidth / 2.0f,
                -bodyHeight / 2.0f,
                -bodyLength / 2.0f,
                bodyWidth,
                bodyHeight,
                bodyLength),
        PartPose.offset(0, 12, 0));

    PartDefinition head =
        parts.addOrReplaceChild(
            "head",
            CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4, -6, 8, 8, 8),
            PartPose.offset(0, 8, -bodyLength / 2.0f - 4.0f));

    float legX = bodyWidth / 2.0f - 1.5f;
    parts.addOrReplaceChild(
        "right_front_leg",
        CubeListBuilder.create().texOffs(0, 32).addBox(-2, 0, -2, 4, 8, 4),
        PartPose.offset(-legX, 16, -bodyLength / 2.0f + 3.0f));
    parts.addOrReplaceChild(
        "left_front_leg",
        CubeListBuilder.create().texOffs(0, 32).addBox(-2, 0, -2, 4, 8, 4),
        PartPose.offset(legX, 16, -bodyLength / 2.0f + 3.0f));
    parts.addOrReplaceChild(
        "right_back_leg",
        CubeListBuilder.create().texOffs(0, 32).addBox(-2, 0, -2, 4, 8, 4),
        PartPose.offset(-legX, 16, bodyLength / 2.0f - 3.0f));
    parts.addOrReplaceChild(
        "left_back_leg",
        CubeListBuilder.create().texOffs(0, 32).addBox(-2, 0, -2, 4, 8, 4),
        PartPose.offset(legX, 16, bodyLength / 2.0f - 3.0f));

    switch (variant) {
      case FENRIR -> {
        head.addOrReplaceChild(
            "right_ear",
            CubeListBuilder.create().texOffs(40, 32).addBox(-1, -4, -1, 2, 4, 2),
            PartPose.offset(-3, -4, -1));
        head.addOrReplaceChild(
            "left_ear",
            CubeListBuilder.create().texOffs(40, 32).addBox(-1, -4, -1, 2, 4, 2),
            PartPose.offset(3, -4, -1));
        parts.addOrReplaceChild(
            "tail",
            CubeListBuilder.create().texOffs(32, 40).addBox(-1.5f, -2, 0, 3, 10, 3),
            PartPose.offsetAndRotation(0, 8, bodyLength / 2.0f, 0.9f, 0, 0));
      }
      case SPHINX -> {
        parts.addOrReplaceChild(
            "tail",
            CubeListBuilder.create().texOffs(48, 40).addBox(-1.5f, -3, 0, 3, 10, 3),
            PartPose.offsetAndRotation(0, 8, bodyLength / 2.0f, 0.9f, 0, 0));
        parts.addOrReplaceChild(
            "right_wing",
            CubeListBuilder.create().texOffs(0, 44).addBox(-1, -10, 0, 2, 12, 12),
            PartPose.offsetAndRotation(-bodyWidth / 2.0f - 1.0f, 9, 0, 0, 0, -0.45f));
        parts.addOrReplaceChild(
            "left_wing",
            CubeListBuilder.create().texOffs(0, 44).addBox(-1, -10, 0, 2, 12, 12),
            PartPose.offsetAndRotation(bodyWidth / 2.0f + 1.0f, 9, 0, 0, 0, 0.45f));
        parts.addOrReplaceChild(
            "head_cloth",
            CubeListBuilder.create().texOffs(44, 32).addBox(-5, -5, -6, 10, 10, 2),
            PartPose.offset(0, 7, -bodyLength / 2.0f - 6.0f));
      }
      case KITSUNE -> {
        for (int i = 0; i < 4; i++) {
          float offset = (i - 1.5f) * 3.0f;
          float yaw = (i - 1.5f) * 0.35f;
          parts.addOrReplaceChild(
              "tail_" + i,
              CubeListBuilder.create().texOffs(32 + i * 4, 40).addBox(-1.5f, -3, 0, 3, 9, 3),
              PartPose.offsetAndRotation(offset, 8, bodyLength / 2.0f, 0.8f, yaw, 0));
        }
        parts.addOrReplaceChild(
            "tail",
            CubeListBuilder.create().texOffs(48, 40).addBox(-1.5f, -3, 0, 3, 9, 3),
            PartPose.offsetAndRotation(0, 6, bodyLength / 2.0f, 0.8f, 0, 0));
      }
    }

    this.root = LayerDefinition.create(mesh, 64, 64).bakeRoot();
    this.head = this.root.getChild("head");
    this.rightFrontLeg = this.root.getChild("right_front_leg");
    this.leftFrontLeg = this.root.getChild("left_front_leg");
    this.rightBackLeg = this.root.getChild("right_back_leg");
    this.leftBackLeg = this.root.getChild("left_back_leg");
    this.tail = this.root.getChild("tail");
  }

  @Override
  public ModelPart root() {
    return root;
  }

  @Override
  public void setupAnim(
      T entity,
      float limbSwing,
      float limbSwingAmount,
      float ageInTicks,
      float netHeadYaw,
      float headPitch) {
    this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0f);
    this.head.xRot = headPitch * ((float) Math.PI / 180.0f);
    float swing = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount;
    float opposite = Mth.cos(limbSwing * 0.6662f + (float) Math.PI) * 1.4f * limbSwingAmount;
    this.rightFrontLeg.xRot = swing;
    this.leftBackLeg.xRot = swing;
    this.leftFrontLeg.xRot = opposite;
    this.rightBackLeg.xRot = opposite;
    this.tail.yRot = Mth.cos(ageInTicks * 0.1f) * 0.35f;
  }
}
