package com.example.glshaderlab.models;

/**
 * 示例项数据模型
 * 用于在主界面列表中显示每个 OpenGL 示例的信息
 */
public class SampleItem {
    // 示例名称
    private String name;

    // 示例描述
    private String description;

    // 对应的 Activity 类
    private Class<?> activityClass;

    /**
     * @param name 示例名称
     * @param description 示例描述
     * @param activityClass 对应的 Activity 类
     */
    public SampleItem(String name, String description, Class<?> activityClass) {
        this.name = name;
        this.description = description;
        this.activityClass = activityClass;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Class<?> getActivityClass() {
        return activityClass;
    }

    public void setActivityClass(Class<?> activityClass) {
        this.activityClass = activityClass;
    }
}
