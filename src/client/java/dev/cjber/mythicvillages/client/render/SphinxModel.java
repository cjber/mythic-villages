package dev.cjber.mythicvillages.client.render;

import dev.cjber.mythicvillages.entity.Sphinx;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Winged lion guardian with a pharaoh headdress. */
public class SphinxModel<T extends Sphinx> extends HierarchicalModel<T> {
  private final ModelPart root;
  private final ModelPart head;
  private final ModelPart rightWing;
  private final ModelPart leftWing;
  private final ModelPart tail;
  private final ModelPart rightFrontLeg;
  private final ModelPart leftFrontLeg;
  private final ModelPart rightBackLeg;
  private final ModelPart leftBackLeg;

  public SphinxModel() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition parts = mesh.getRoot();

    parts.addOrReplaceChild(
        "body",
        CubeListBuilder.create().texOffs(0, 0).addBox(-7, -4, -10, 14, 10, 20),
        PartPose.offset(0, 9, 0));
    parts.addOrReplaceChild(
        "chest",
        CubeListBuilder.create().texOffs(69, 0).addBox(-6, -4, -3, 12, 8, 5),
        PartPose.offset(0, 9, -9));

    PartDefinition head =
        parts.addOrReplaceChild(
            "head",
            CubeListBuilder.create().texOffs(0, 31).addBox(-4, -8, -4, 8, 10, 8),
            PartPose.offset(0, 4, -13));
    head.addOrReplaceChild(
        "nose",
        CubeListBuilder.create().texOffs(33, 31).addBox(-1, -1, -1, 2, 3, 2),
        PartPose.offset(0, 0, -4.5f));
    head.addOrReplaceChild(
        "nemes_top",
        CubeListBuilder.create().texOffs(42, 31).addBox(-5, -2.5f, -5, 10, 3, 10),
        PartPose.offset(0, -8, 0));
    head.addOrReplaceChild(
        "nemes_back",
        CubeListBuilder.create().texOffs(83, 31).addBox(-5, -3, 0, 10, 10, 3),
        PartPose.offset(0, -7, 4));
    head.addOrReplaceChild(
        "nemes_side_right",
        CubeListBuilder.create().texOffs(0, 50).addBox(-1, -4, -4, 2, 9, 8),
        PartPose.offset(-4.5f, -3, 0));
    head.addOrReplaceChild(
        "nemes_side_left",
        CubeListBuilder.create().texOffs(0, 50).addBox(-1, -4, -4, 2, 9, 8),
        PartPose.offset(4.5f, -3, 0));
    head.addOrReplaceChild(
        "beard",
        CubeListBuilder.create().texOffs(21, 50).addBox(-1, 0, -1, 2, 4, 2),
        PartPose.offset(0, 2, -4));
    head.addOrReplaceChild(
        "uraeus",
        CubeListBuilder.create().texOffs(30, 50).addBox(-1, -2, -1, 2, 3, 2),
        PartPose.offset(0, -5, -4));

    PartDefinition rightWing =
        parts.addOrReplaceChild(
            "right_wing",
            CubeListBuilder.create()
                .texOffs(39, 50)
                .addBox(-12, -5, -1.5f, 14, 10, 3)
                .texOffs(74, 50)
                .addBox(-18, -2, -1, 10, 8, 2),
            PartPose.offsetAndRotation(-4, 4, 5, 0.1f, 0.35f, 0.4f));
    parts.addOrReplaceChild(
        "left_wing",
        CubeListBuilder.create()
            .texOffs(39, 50)
            .addBox(-2, -5, -1.5f, 14, 10, 3)
            .texOffs(74, 50)
            .addBox(8, -2, -1, 10, 8, 2),
        PartPose.offsetAndRotation(4, 4, 5, 0.1f, -0.35f, -0.4f));

    parts.addOrReplaceChild(
        "right_front_leg",
        CubeListBuilder.create()
            .texOffs(99, 50)
            .addBox(-2.5f, 0, -3.5f, 5, 9, 7)
            .texOffs(31, 75)
            .addBox(-3, 6, -4, 6, 3, 8),
        PartPose.offset(-4.5f, 15, -7));
    parts.addOrReplaceChild(
        "left_front_leg",
        CubeListBuilder.create()
            .texOffs(99, 50)
            .addBox(-2.5f, 0, -3.5f, 5, 9, 7)
            .texOffs(31, 75)
            .addBox(-3, 6, -4, 6, 3, 8),
        PartPose.offset(4.5f, 15, -7));
    parts.addOrReplaceChild(
        "right_back_leg",
        CubeListBuilder.create()
            .texOffs(0, 75)
            .addBox(-3.5f, -1, -4, 7, 8, 8)
            .texOffs(31, 75)
            .addBox(-3, 5, -4, 6, 3, 8),
        PartPose.offset(-4.5f, 16, 8));
    parts.addOrReplaceChild(
        "left_back_leg",
        CubeListBuilder.create()
            .texOffs(0, 75)
            .addBox(-3.5f, -1, -4, 7, 8, 8)
            .texOffs(31, 75)
            .addBox(-3, 5, -4, 6, 3, 8),
        PartPose.offset(4.5f, 16, 8));

    PartDefinition tail =
        parts.addOrReplaceChild(
            "tail",
            CubeListBuilder.create().texOffs(60, 75).addBox(-1.5f, -1.5f, 0, 3, 3, 11),
            PartPose.offsetAndRotation(0, 9, 10, 0.7f, 0, 0));
    tail.addOrReplaceChild(
        "tail_tuft",
        CubeListBuilder.create().texOffs(89, 75).addBox(-2, -2, 0, 4, 4, 4),
        PartPose.offset(0, 0, 11));

    this.root = LayerDefinition.create(mesh, 128, 128).bakeRoot();
    this.head = root.getChild("head");
    this.rightWing = root.getChild("right_wing");
    this.leftWing = root.getChild("left_wing");
    this.tail = root.getChild("tail");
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
    float flap = Mth.sin(ageInTicks * 0.08f) * 0.08f;
    this.rightWing.zRot = 0.4f + flap;
    this.leftWing.zRot = -0.4f - flap;
    this.tail.yRot = Mth.cos(ageInTicks * 0.1f) * 0.35f;
  }
}
