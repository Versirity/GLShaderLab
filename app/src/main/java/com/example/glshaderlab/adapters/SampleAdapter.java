package com.example.glshaderlab.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glshaderlab.R;
import com.example.glshaderlab.models.SampleItem;

import java.util.List;

/**
 * 示例列表适配器
 * 用于在 RecyclerView 中显示 OpenGL 示例列表
 */
public class SampleAdapter extends RecyclerView.Adapter<SampleAdapter.ViewHolder> {

    private List<SampleItem> samples;
    private Context context;

    /**
     * @param context 上下文
     * @param samples 示例列表
     */
    public SampleAdapter(Context context, List<SampleItem> samples) {
        this.context = context;
        this.samples = samples;
    }

    /**
     * 创建 ViewHolder
     * 当 RecyclerView 需要新的 ViewHolder 来显示项时调用
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // 加载列表项布局
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_sample, parent, false);
        return new ViewHolder(view);
    }

    /**
     * 绑定数据到 ViewHolder
     * 将数据显示在指定位置的 ViewHolder 中
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // 获取当前位置的示例数据
        SampleItem sample = samples.get(position);

        // 设置示例名称
        holder.nameTextView.setText(sample.getName());

        // 设置示例描述
        holder.descriptionTextView.setText(sample.getDescription());

        // 设置点击事件：点击后跳转到对应的示例 Activity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, sample.getActivityClass());
            context.startActivity(intent);
        });
    }

    /**
     * 返回列表项数量
     */
    @Override
    public int getItemCount() {
        return samples.size();
    }

    /**
     * ViewHolder 类
     * 缓存列表项中的视图引用，提高性能
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView descriptionTextView;

        ViewHolder(View itemView) {
            super(itemView);
            // 获取并缓存视图引用
            nameTextView = itemView.findViewById(R.id.sample_name);
            descriptionTextView = itemView.findViewById(R.id.sample_description);
        }
    }
}
