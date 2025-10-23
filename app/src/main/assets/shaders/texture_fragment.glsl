#version 320 es
// 片段着色器：显示纹理

precision mediump float;

// 从顶点着色器接收的纹理坐标
in vec2 v_TexCoord;

// 输出颜色
layout(location = 0) out vec4 fragColor;

// 纹理采样器
// 这个纹理是由 compute shader 生成的
uniform sampler2D u_Texture;

void main() {
    // 从纹理中采样颜色
    // texture() 函数根据纹理坐标从纹理中读取颜色值
    fragColor = texture(u_Texture, v_TexCoord);
}
