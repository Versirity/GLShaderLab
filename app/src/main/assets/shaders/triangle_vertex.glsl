// 顶点着色器
// 负责处理每个顶点的位置和属性

// 顶点位置属性
// 从应用程序传入的每个顶点的坐标 (x, y, z, w)
attribute vec4 a_Position;

// 顶点颜色属性
// 从应用程序传入的每个顶点的颜色 (r, g, b, a)
attribute vec4 a_Color;

// 变量：将颜色传递给片段着色器
// varying 变量会在顶点之间自动插值
varying vec4 v_Color;

void main() {
    // 将输入的颜色传递给片段着色器
    v_Color = a_Color;

    // gl_Position 是内置变量，表示顶点的最终位置
    // 这里直接使用输入的位置，不做任何变换
    gl_Position = a_Position;
}
