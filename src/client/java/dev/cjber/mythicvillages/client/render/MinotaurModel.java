package dev.cjber.mythicvillages.client.render;

import dev.cjber.mythicvillages.entity.Minotaur;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Biped bull-headed guardian model with horns. */
public class MinotaurModel<T extends Minotaur> extends HierarchicalModel<T> {
  private final ModelPart root;
  private final ModelPart head;
  private final ModelPart rightArm;
  private final ModelPart leftArm;
  private final ModelPart rightLeg;
  private final ModelPart leftLeg;

  public MinotaurModel() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition parts = mesh.getRoot();

    PartDefinition head =
        parts.addOrReplaceChild(
            "head",
            CubeListBuilder.create().texOffs(0, 0).addBox(-5, -10, -5, 10, 10, 10),
            PartPose.offset(0, 2, 0));
    head.addOrReplaceChild(
        "right_horn",
        CubeListBuilder.create().texOffs(40, 0).addBox(-4, -2, -1, 5, 2, 2),
        PartPose.offsetAndRotation(-5, -8, 0, 0, 0, 0.5f));
    head.addOrReplaceChild(
        "left_horn",
        CubeListBuilder.create().texOffs(40, 0).addBox(-1, -2, -1, 5, 2, 2),
        PartPose.offsetAndRotation(5, -8, 0, 0, 0, -0.5f));

    parts.addOrReplaceChild(
        "body",
        CubeListBuilder.create().texOffs(32, 8).addBox(-7, 0, -4, 14, 14, 8),
        PartPose.offset(0, 2, 0));
    parts.addOrReplaceChild(
        "right_arm",
        CubeListBuilder.create().texOffs(32, 32).addBox(-2.5f, -1, -2.5f, 5, 16, 5),
        PartPose.offset(-9, 4, 0));
    parts.addOrReplaceChild(
        "left_arm",
        CubeListBuilder.create().texOffs(32, 32).addBox(-2.5f, -1, -2.5f, 5, 16, 5),
        PartPose.offset(9, 4, 0));
    parts.addOrReplaceChild(
        "right_leg",
        CubeListBuilder.create().texOffs(0, 32).addBox(-2.5f, 0, -2.5f, 5, 14, 5),
        PartPose.offset(-4, 16, 0));
    parts.addOrReplaceChild(
        "left_leg",
        CubeListBuilder.create().texOffs(0, 32).addBox(-2.5f, 0, -2.5f, 5, 14, 5),
        PartPose.offset(4, 16, 0));

    this.root = LayerDefinition.create(mesh, 64, 64).bakeRoot();
    this.head = root.getChild("head");
    this.rightArm = root.getChild("right_arm");
    this.leftArm = root.getChild("left_arm");
    this.rightLeg = root.getChild("right_leg");
    this.leftLeg = root.getChild("left_leg");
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
    this.rightLeg.xRot = swing;
    this.leftLeg.xRot = opposite;
    this.rightArm.xRot = opposite * 0.7f;
    this.leftArm.xRot = swing * 0.7f;
  }
}
