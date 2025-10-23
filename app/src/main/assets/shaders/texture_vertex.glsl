#version 320 es
// 顶点着色器：用于显示纹理的四边形

// 顶点位置
layout(location = 0) in vec4 a_Position;

// 纹理坐标
layout(location = 1) in vec2 a_TexCoord;

// 输出到片段着色器的纹理坐标
out vec2 v_TexCoord;

void main() {
    // 传递纹理坐标给片段着色器
    v_TexCoord = a_TexCoord;

    // 设置顶点位置
    gl_Position = a_Position;
}
