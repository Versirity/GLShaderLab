#version 320 es
// 场景片段着色器

precision mediump float;

// 从顶点着色器接收的颜色
in vec4 v_Color;

// 输出颜色
layout(location = 0) out vec4 fragColor;

void main() {
    // 直接使用顶点颜色
    fragColor = v_Color;
}
