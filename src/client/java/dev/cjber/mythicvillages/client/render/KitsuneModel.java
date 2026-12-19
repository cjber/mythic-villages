package dev.cjber.mythicvillages.client.render;

import dev.cjber.mythicvillages.entity.Kitsune;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Nine tailed fox spirit with a red collar and gold bell. */
public class KitsuneModel<T extends Kitsune> extends HierarchicalModel<T> {
  private final ModelPart root;
  private final ModelPart head;
  private final ModelPart[] tails = new ModelPart[9];
  private final float[] tailYaw = new float[9];
  private final ModelPart rightFrontLeg;
  private final ModelPart leftFrontLeg;
  private final ModelPart rightBackLeg;
  private final ModelPart leftBackLeg;

  public KitsuneModel() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition parts = mesh.getRoot();

    parts.addOrReplaceChild(
        "body",
        CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4, -8, 8, 8, 16),
        PartPose.offset(0, 10, 0));
    parts.addOrReplaceChild(
        "ruff",
        CubeListBuilder.create().texOffs(49, 0).addBox(-3.5f, -3, -3, 7, 5, 5),
        PartPose.offset(0, 9, -7));

    PartDefinition head =
        parts.addOrReplaceChild(
            "head",
            CubeListBuilder.create().texOffs(74, 0).addBox(-4, -3, -4, 8, 7, 8),
            PartPose.offset(0, 6, -10));
    head.addOrReplaceChild(
        "snout",
        CubeListBuilder.create().texOffs(107, 0).addBox(-1.5f, -1, -4, 3, 3, 4),
        PartPose.offset(0, 1, -4));
    head.addOrReplaceChild(
        "ear_right",
        CubeListBuilder.create().texOffs(0, 25).addBox(-1, -5, 0, 2, 5, 2),
        PartPose.offsetAndRotation(-3, -3, 0, -0.1f, 0, -0.2f));
    head.addOrReplaceChild(
        "ear_left",
        CubeListBuilder.create().texOffs(0, 25).addBox(-1, -5, 0, 2, 5, 2),
        PartPose.offsetAndRotation(3, -3, 0, -0.1f, 0, 0.2f));

    parts.addOrReplaceChild(
        "collar",
        CubeListBuilder.create().texOffs(67, 25).addBox(-3.5f, -1, -3, 7, 2, 6),
        PartPose.offset(0, 9, -6));
    parts.addOrReplaceChild(
        "bell",
        CubeListBuilder.create().texOffs(94, 25).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3),
        PartPose.offset(0, 10.5f, -9.5f));

    parts.addOrReplaceChild(
        "right_front_leg",
        CubeListBuilder.create()
            .texOffs(9, 25)
            .addBox(-1.5f, 0, -1.5f, 3, 10, 3)
            .texOffs(22, 25)
            .addBox(-2, 8, -2.5f, 4, 2, 5),
        PartPose.offset(-2.5f, 14, -5));
    parts.addOrReplaceChild(
        "left_front_leg",
        CubeListBuilder.create()
            .texOffs(9, 25)
            .addBox(-1.5f, 0, -1.5f, 3, 10, 3)
            .texOffs(22, 25)
            .addBox(-2, 8, -2.5f, 4, 2, 5),
        PartPose.offset(2.5f, 14, -5));
    parts.addOrReplaceChild(
        "right_back_leg",
        CubeListBuilder.create()
            .texOffs(9, 25)
            .addBox(-1.5f, 0, -1.5f, 3, 10, 3)
            .texOffs(22, 25)
            .addBox(-2, 8, -2.5f, 4, 2, 5),
        PartPose.offset(-2.5f, 14, 5));
    parts.addOrReplaceChild(
        "left_back_leg",
        CubeListBuilder.create()
            .texOffs(9, 25)
            .addBox(-1.5f, 0, -1.5f, 3, 10, 3)
            .texOffs(22, 25)
            .addBox(-2, 8, -2.5f, 4, 2, 5),
        PartPose.offset(2.5f, 14, 5));

    for (int i = 0; i < 9; i++) {
      float spread = (i - 4) / 4.0f;
      float yaw = spread * 0.75f;
      float pitch = -0.2f - Math.abs(spread) * 0.15f;
      parts.addOrReplaceChild(
          "tail_" + i,
          CubeListBuilder.create()
              .texOffs(41, 25)
              .addBox(-1.5f, -10, -1.5f, 3, 10, 3)
              .texOffs(54, 25)
              .addBox(-1.5f, -15, -1.5f, 3, 5, 3),
          PartPose.offsetAndRotation(
              spread * 3.5f, 9.0f - Math.abs(spread) * 0.5f, 8, pitch, yaw, spread * 0.35f));
      tailYaw[i] = yaw;
    }

    this.root = LayerDefinition.create(mesh, 128, 128).bakeRoot();
    for (int i = 0; i < tails.length; i++) {
      tails[i] = root.getChild("tail_" + i);
    }
    this.head = root.getChild("head");
    this.rightFrontLeg = root.getChild("right_front_leg");
    this.leftFrontLeg = root.getChild("left_front_leg");
    this.rightBackLeg = root.getChild("right_back_leg");
    this.leftBackLeg = root.getChild("left_back_leg");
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
    float swing = Mth.cos(limbSwing * 0.6662f) * 1.2f * limbSwingAmount;
    float opposite = Mth.cos(limbSwing * 0.6662f + (float) Math.PI) * 1.2f * limbSwingAmount;
    this.rightFrontLeg.xRot = swing;
    this.leftFrontLeg.xRot = opposite;
    this.rightBackLeg.xRot = opposite;
    this.leftBackLeg.xRot = swing;
    for (int i = 0; i < tails.length; i++) {
      this.tails[i].yRot = tailYaw[i] + Mth.sin(ageInTicks * 0.12f + i * 0.55f) * 0.12f;
    }
  }
}
