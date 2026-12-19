package dev.cjber.mythicvillages.client.render;

import dev.cjber.mythicvillages.entity.Fenrir;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Great wolf guardian with a heavy neck ruff and iron collar. */
public class FenrirModel<T extends Fenrir> extends HierarchicalModel<T> {
  private final ModelPart root;
  private final ModelPart head;
  private final ModelPart tailBase;
  private final ModelPart tailMid;
  private final ModelPart rightFrontLeg;
  private final ModelPart leftFrontLeg;
  private final ModelPart rightBackLeg;
  private final ModelPart leftBackLeg;

  public FenrirModel() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition parts = mesh.getRoot();

    PartDefinition body =
        parts.addOrReplaceChild(
            "body",
            CubeListBuilder.create().texOffs(0, 0).addBox(-6, -3, -11, 12, 9, 22),
            PartPose.offset(0, 9, 0));
    body.addOrReplaceChild(
        "mane_front",
        CubeListBuilder.create().texOffs(0, 67).addBox(-2.5f, -7, -2, 5, 7, 4),
        PartPose.offsetAndRotation(0, -2, -4, -0.35f, 0, 0));
    body.addOrReplaceChild(
        "mane_mid",
        CubeListBuilder.create().texOffs(0, 67).addBox(-2.5f, -7, -2, 5, 7, 4),
        PartPose.offsetAndRotation(0, -3, 1, -0.25f, 0, 0));
    body.addOrReplaceChild(
        "mane_back",
        CubeListBuilder.create().texOffs(0, 67).addBox(-2.5f, -7, -2, 5, 7, 4),
        PartPose.offsetAndRotation(0, -2, 6, -0.15f, 0, 0));

    PartDefinition neck =
        parts.addOrReplaceChild(
            "neck",
            CubeListBuilder.create().texOffs(69, 0).addBox(-4, -4, -6, 8, 8, 6),
            PartPose.offsetAndRotation(0, 8, -11, -0.25f, 0, 0));
    neck.addOrReplaceChild(
        "collar",
        CubeListBuilder.create().texOffs(19, 67).addBox(-4.5f, -1, -4, 9, 2, 8),
        PartPose.offset(0, 0, -3));

    PartDefinition head =
        parts.addOrReplaceChild(
            "head",
            CubeListBuilder.create().texOffs(0, 32).addBox(-5, -4, -5, 10, 9, 9),
            PartPose.offset(0, 7, -17));
    head.addOrReplaceChild(
        "snout",
        CubeListBuilder.create().texOffs(39, 32).addBox(-3, -1, -7, 6, 5, 7),
        PartPose.offset(0, 1, -5));
    head.addOrReplaceChild(
        "jaw",
        CubeListBuilder.create().texOffs(66, 32).addBox(-2.5f, 0, -6, 5, 2, 6),
        PartPose.offset(0, 4, -5));
    head.addOrReplaceChild(
        "nose",
        CubeListBuilder.create().texOffs(89, 32).addBox(-1, -1, -1, 2, 2, 2),
        PartPose.offset(0, 0, -12));
    head.addOrReplaceChild(
        "ear_right",
        CubeListBuilder.create().texOffs(98, 32).addBox(-1.5f, -5, 0, 3, 6, 2),
        PartPose.offsetAndRotation(-3.5f, -4, 0, -0.15f, 0, -0.2f));
    head.addOrReplaceChild(
        "ear_left",
        CubeListBuilder.create().texOffs(98, 32).addBox(-1.5f, -5, 0, 3, 6, 2),
        PartPose.offsetAndRotation(3.5f, -4, 0, -0.15f, 0, 0.2f));

    parts.addOrReplaceChild(
        "right_front_leg",
        CubeListBuilder.create()
            .texOffs(0, 51)
            .addBox(-2.5f, 0, -3, 5, 9, 6)
            .texOffs(23, 51)
            .addBox(-3, 6, -4, 6, 3, 7),
        PartPose.offset(-4.5f, 15, -7));
    parts.addOrReplaceChild(
        "left_front_leg",
        CubeListBuilder.create()
            .texOffs(0, 51)
            .addBox(-2.5f, 0, -3, 5, 9, 6)
            .texOffs(23, 51)
            .addBox(-3, 6, -4, 6, 3, 7),
        PartPose.offset(4.5f, 15, -7));
    parts.addOrReplaceChild(
        "right_back_leg",
        CubeListBuilder.create()
            .texOffs(0, 51)
            .addBox(-2.5f, 0, -3, 5, 9, 6)
            .texOffs(23, 51)
            .addBox(-3, 6, -4, 6, 3, 7),
        PartPose.offset(-4.5f, 15, 8));
    parts.addOrReplaceChild(
        "left_back_leg",
        CubeListBuilder.create()
            .texOffs(0, 51)
            .addBox(-2.5f, 0, -3, 5, 9, 6)
            .texOffs(23, 51)
            .addBox(-3, 6, -4, 6, 3, 7),
        PartPose.offset(4.5f, 15, 8));

    PartDefinition tailBase =
        parts.addOrReplaceChild(
            "tail_base",
            CubeListBuilder.create().texOffs(50, 51).addBox(-2, -2, 0, 4, 4, 9),
            PartPose.offsetAndRotation(0, 9, 11, 0.75f, 0, 0));
    PartDefinition tailMid =
        tailBase.addOrReplaceChild(
            "tail_mid",
            CubeListBuilder.create().texOffs(77, 51).addBox(-2.5f, -2.5f, 0, 5, 5, 8),
            PartPose.offsetAndRotation(0, 0, 9, -0.25f, 0, 0));
    tailMid.addOrReplaceChild(
        "tail_tip",
        CubeListBuilder.create().texOffs(104, 51).addBox(-2, -2, 0, 4, 4, 7),
        PartPose.offsetAndRotation(0, 0, 8, -0.2f, 0, 0));

    this.root = LayerDefinition.create(mesh, 128, 128).bakeRoot();
    this.head = root.getChild("head");
    this.tailBase = root.getChild("tail_base");
    this.tailMid = root.getChild("tail_base").getChild("tail_mid");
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
    float swing = Mth.cos(limbSwing * 0.6662f) * 1.3f * limbSwingAmount;
    float opposite = Mth.cos(limbSwing * 0.6662f + (float) Math.PI) * 1.3f * limbSwingAmount;
    this.rightFrontLeg.xRot = swing;
    this.leftFrontLeg.xRot = opposite * 0.7f;
    this.rightBackLeg.xRot = opposite;
    this.leftBackLeg.xRot = swing * 0.7f;
    float sway = Mth.cos(ageInTicks * 0.13f);
    this.tailBase.yRot = sway * 0.45f;
    this.tailMid.yRot = sway * 0.25f;
  }
}
