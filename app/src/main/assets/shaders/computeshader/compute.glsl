#version 320 es
// Compute Shader 示例：生成渐变图案

// 设置默认精度 - Compute Shader 中也需要精度限定符
precision highp float;
precision highp int;
precision highp image2D;

// Compute Shader 的工作组大小
// 这里设置为 16x16，意味着每个工作组处理 16x16 = 256 个像素
// local_size_x 和 local_size_y 定义了本地工作组的维度
layout(local_size_x = 16, local_size_y = 16) in;

// 输出图像纹理
// binding = 0 指定绑定点为 0
// rgba8 表示每个像素 4 个通道（RGBA），每个通道 8 位
// writeonly 表示这是一个只写的图像（我们只向其写入数据）
layout(binding = 0, rgba8) writeonly uniform highp image2D outputImage;

// uniform 变量：从应用程序传入的时间值，用于动画效果
uniform float u_Time;

void main() {
    // gl_GlobalInvocationID 是当前线程的全局 ID
    // gl_GlobalInvocationID.xy 就是当前要处理的像素坐标
//    输出范围是[0, imageSize - 1] 比如（200，100）的图像，x 范围是0-199，y范围是0-99
//    对应关系：工作组 (16, 8) 的本地线程 (0, 0) → 全局 ID (256, 128)
    ivec2 pixelCoord = ivec2(gl_GlobalInvocationID.xy);

//    imageSize() 是内置函数，查询图像纹理的尺寸
//    imageSize = ivec2(512, 512)
    ivec2 imageSize = imageSize(outputImage);

    // 检查是否在图像范围内（边界检查）
    if (pixelCoord.x >= imageSize.x || pixelCoord.y >= imageSize.y) {
        return;
    }

    // 将像素坐标归一化到 [0, 1] 范围
    vec2 uv = vec2(pixelCoord) / vec2(imageSize);

    // 生成渐变颜色
    // 方案1: 简单的左到右渐变（红色到蓝色）
    // vec4 color = vec4(uv.x, 0.0, 1.0 - uv.x, 1.0);

    // 方案2: 带动画的径向渐变
    // 计算从中心的距离
    /**
    uv = vec2(0.5, 0.25)
    center = vec2(0.5, 0.5)
        dx = 0.5 - 0.5 = 0.0
        dy = 0.25 - 0.5 = -0.25
        dist = sqrt(dx² + dy²) = sqrt(0.0 + 0.0625) = 0.25
    **/
    vec2 center = vec2(0.5, 0.5);
    float dist = distance(uv, center);

    // 使用距离和时间创建动画效果 [0,1] 波浪效果
    float wave = sin(dist * 10.0 - u_Time * 2.0) * 0.5 + 0.5;

    // 生成彩虹色
//    vec3 color = vec3(-0.2,-0.1,-0.5
//    );
    vec3 color = vec3(
        sin(dist * 5.0 - u_Time) * 0.5 + 0.5,        // 红色通道
        sin(dist * 5.0 - u_Time + 2.094) * 0.5 + 0.5, // 绿色通道（相位偏移 2π/3）
        sin(dist * 5.0 - u_Time + 4.188) * 0.5 + 0.5  // 蓝色通道（相位偏移 4π/3）
    );

    // 应用波浪效果调制亮度
    color *= wave;

    // 将计算出的颜色写入输出图像
    // imageStore 用于将数据写入图像
    imageStore(outputImage, pixelCoord, vec4(color, 1.0));
}
