#version 320 es
// 指定 GLSL 版本为 3.20 ES（OpenGL ES 3.2）
// 这是现代 OpenGL ES 的着色器语言版本

// 顶点着色器
// 负责处理每个顶点的位置和属性

// 顶点位置属性（输入）
// layout(location = 0) 明确指定属性位置为 0
// in 替代了旧版本的 attribute 关键字（OpenGL ES 3.0+）
layout(location = 0) in vec4 a_Position;

// 顶点颜色属性（输入）
// layout(location = 1) 明确指定属性位置为 1
layout(location = 1) in vec4 a_Color;

// 输出变量：将颜色传递给片段着色器
// out 替代了旧版本的 varying 关键字（OpenGL ES 3.0+）
// 会在顶点之间自动进行线性插值
out vec4 v_Color;

void main() {
    // 将输入的颜色传递给片段着色器
    v_Color = a_Color;

    // gl_Position 是内置变量，表示顶点的最终位置
    // 这里直接使用输入的位置，不做任何变换
    gl_Position = a_Position;
}
