#version 320 es

// ========== 步骤1: 定义输入属性 ==========
// TODO: 定义位置属性 (location = 0, vec4 类型)
// 提示: layout(location = 0) in vec4 a_Position;


// TODO: 定义颜色属性 (location = 1, vec4 类型)


// ========== 步骤2: 定义 Uniform 变量 ==========
// TODO: 定义 MVP 矩阵 uniform
// 提示: uniform mat4 u_MVPMatrix;


// ========== 步骤3: 定义输出变量 ==========
// TODO: 定义传递给 fragment shader 的颜色变量
// 提示: out vec4 v_Color;


void main() {
    // ========== 步骤4: 传递颜色到 fragment shader ==========
    // TODO: 将输入颜色赋值给输出颜色
    // 提示: v_Color = a_Color;


    // ========== 步骤5: 应用 MVP 变换 ==========
    // TODO: 使用 MVP 矩阵变换顶点位置
    // 提示: gl_Position = u_MVPMatrix * a_Position;
    // 解释: 这会将顶点从模型空间 → 世界空间 → 视图空间 → 裁剪空间

}