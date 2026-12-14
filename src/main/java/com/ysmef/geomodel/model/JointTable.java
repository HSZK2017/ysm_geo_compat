package com.ysmef.geomodel.model;

/** Preserve the GEO 1.x string constants and ID_* aliases for embedded users. */
public final class JointTable {
    static final BipedMapping.Profile PROFILE = BipedMapping.Profile.TLM;

    private JointTable() {}

    public static final int COUNT = BipedJoints.COUNT;
    public static final String[] NAMES = BipedJoints.NAMES;
    public static final int[] PARENTS = BipedJoints.PARENTS;

    public static final int ID_ROOT = BipedJoints.ROOT;
    public static final int ID_THIGH_R = BipedJoints.THIGH_R;
    public static final int ID_LEG_R = BipedJoints.LEG_R;
    public static final int ID_KNEE_R = BipedJoints.KNEE_R;
    public static final int ID_THIGH_L = BipedJoints.THIGH_L;
    public static final int ID_LEG_L = BipedJoints.LEG_L;
    public static final int ID_KNEE_L = BipedJoints.KNEE_L;
    public static final int ID_TORSO = BipedJoints.TORSO;
    public static final int ID_CHEST = BipedJoints.CHEST;
    public static final int ID_HEAD = BipedJoints.HEAD;
    public static final int ID_SHOULDER_R = BipedJoints.SHOULDER_R;
    public static final int ID_ARM_R = BipedJoints.ARM_R;
    public static final int ID_HAND_R = BipedJoints.HAND_R;
    public static final int ID_TOOL_R = BipedJoints.TOOL_R;
    public static final int ID_ELBOW_R = BipedJoints.ELBOW_R;
    public static final int ID_SHOULDER_L = BipedJoints.SHOULDER_L;
    public static final int ID_ARM_L = BipedJoints.ARM_L;
    public static final int ID_HAND_L = BipedJoints.HAND_L;
    public static final int ID_TOOL_L = BipedJoints.TOOL_L;
    public static final int ID_ELBOW_L = BipedJoints.ELBOW_L;

    public static final String ROOT = NAMES[ID_ROOT];
    public static final String THIGH_R = NAMES[ID_THIGH_R];
    public static final String LEG_R = NAMES[ID_LEG_R];
    public static final String KNEE_R = NAMES[ID_KNEE_R];
    public static final String THIGH_L = NAMES[ID_THIGH_L];
    public static final String LEG_L = NAMES[ID_LEG_L];
    public static final String KNEE_L = NAMES[ID_KNEE_L];
    public static final String TORSO = NAMES[ID_TORSO];
    public static final String CHEST = NAMES[ID_CHEST];
    public static final String HEAD = NAMES[ID_HEAD];
    public static final String SHOULDER_R = NAMES[ID_SHOULDER_R];
    public static final String ARM_R = NAMES[ID_ARM_R];
    public static final String HAND_R = NAMES[ID_HAND_R];
    public static final String TOOL_R = NAMES[ID_TOOL_R];
    public static final String ELBOW_R = NAMES[ID_ELBOW_R];
    public static final String SHOULDER_L = NAMES[ID_SHOULDER_L];
    public static final String ARM_L = NAMES[ID_ARM_L];
    public static final String HAND_L = NAMES[ID_HAND_L];
    public static final String TOOL_L = NAMES[ID_TOOL_L];
    public static final String ELBOW_L = NAMES[ID_ELBOW_L];

    public static int idOf(String name) { return BipedJoints.idOf(name); }
    public static String nameOf(int id) { return BipedJoints.nameOf(id); }
}
