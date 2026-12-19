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

/** Armoured bull headed hoplite guardian. */
public class MinotaurModel<T extends Minotaur> extends HierarchicalModel<T> {
  private final ModelPart root;
  private final ModelPart head;
  private final ModelPart rightArm;
  private final ModelPart leftArm;
  private final ModelPart rightLeg;
  private final ModelPart leftLeg;
  private final ModelPart tail;

  public MinotaurModel() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition parts = mesh.getRoot();

    parts.addOrReplaceChild(
        "body",
        CubeListBuilder.create().texOffs(0, 0).addBox(-7, -8, -4, 14, 16, 8),
        PartPose.offset(0, 4, 0));
    parts.addOrReplaceChild(
        "skirt",
        CubeListBuilder.create().texOffs(0, 45).addBox(-7.5f, 7, -4.5f, 15, 5, 9),
        PartPose.ZERO);

    PartDefinition head =
        parts.addOrReplaceChild(
            "head",
            CubeListBuilder.create().texOffs(45, 0).addBox(-5, -12, -5, 10, 12, 10),
            PartPose.offset(0, -4, 0));
    head.addOrReplaceChild(
        "muzzle",
        CubeListBuilder.create().texOffs(86, 0).addBox(-3.5f, -3, -5, 7, 6, 5),
        PartPose.offset(0, -3, -5));
    head.addOrReplaceChild(
        "ear_right",
        CubeListBuilder.create().texOffs(111, 0).addBox(-1, -2.5f, -1.5f, 2, 5, 3),
        PartPose.offsetAndRotation(-5.5f, -8, 0, 0, 0, -0.25f));
    head.addOrReplaceChild(
        "ear_left",
        CubeListBuilder.create().texOffs(111, 0).addBox(-1, -2.5f, -1.5f, 2, 5, 3),
        PartPose.offsetAndRotation(5.5f, -8, 0, 0, 0, 0.25f));
    PartDefinition rightHorn =
        head.addOrReplaceChild(
            "right_horn",
            CubeListBuilder.create().texOffs(0, 25).addBox(-6, -1.5f, -2, 6, 3, 4),
            PartPose.offsetAndRotation(-5, -9, 0, 0, 0, -0.45f));
    rightHorn.addOrReplaceChild(
        "right_horn_tip",
        CubeListBuilder.create().texOffs(21, 25).addBox(-4, -1.5f, -1.5f, 4, 3, 3),
        PartPose.offsetAndRotation(-5, 0, 0, 0, 0, -0.5f));
    PartDefinition leftHorn =
        head.addOrReplaceChild(
            "left_horn",
            CubeListBuilder.create().texOffs(0, 25).addBox(0, -1.5f, -2, 6, 3, 4),
            PartPose.offsetAndRotation(5, -9, 0, 0, 0, 0.45f));
    leftHorn.addOrReplaceChild(
        "left_horn_tip",
        CubeListBuilder.create().texOffs(21, 25).addBox(0, -1.5f, -1.5f, 4, 3, 3),
        PartPose.offsetAndRotation(5, 0, 0, 0, 0, 0.5f));

    parts.addOrReplaceChild(
        "right_arm",
        CubeListBuilder.create()
            .texOffs(36, 25)
            .addBox(-3, 0, -3, 6, 12, 6)
            .texOffs(61, 25)
            .addBox(-3.5f, 12, -3.5f, 7, 4, 7),
        PartPose.offset(-10, -2, 0));
    parts.addOrReplaceChild(
        "left_arm",
        CubeListBuilder.create()
            .texOffs(36, 25)
            .addBox(-3, 0, -3, 6, 12, 6)
            .texOffs(61, 25)
            .addBox(-3.5f, 12, -3.5f, 7, 4, 7),
        PartPose.offset(10, -2, 0));
    parts.addOrReplaceChild(
        "right_leg",
        CubeListBuilder.create().texOffs(90, 25).addBox(-3, 0, -3.5f, 6, 12, 7),
        PartPose.offset(-4.5f, 12, 0));
    parts.addOrReplaceChild(
        "left_leg",
        CubeListBuilder.create().texOffs(90, 25).addBox(-3, 0, -3.5f, 6, 12, 7),
        PartPose.offset(4.5f, 12, 0));
    parts.addOrReplaceChild(
        "tail",
        CubeListBuilder.create()
            .texOffs(49, 45)
            .addBox(-1.5f, 0, 0, 3, 10, 3)
            .texOffs(62, 45)
            .addBox(-2, 10, 0, 4, 5, 4),
        PartPose.offsetAndRotation(0, 6, 4, 0.9f, 0, 0));

    this.root = LayerDefinition.create(mesh, 128, 128).bakeRoot();
    this.head = root.getChild("head");
    this.rightArm = root.getChild("right_arm");
    this.leftArm = root.getChild("left_arm");
    this.rightLeg = root.getChild("right_leg");
    this.leftLeg = root.getChild("left_leg");
    this.tail = root.getChild("tail");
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
    this.rightLeg.xRot = swing;
    this.leftLeg.xRot = opposite;
    this.rightArm.xRot = opposite * 0.6f;
    this.leftArm.xRot = swing * 0.6f;
    this.tail.yRot = Mth.cos(ageInTicks * 0.12f) * 0.35f;
  }
}
