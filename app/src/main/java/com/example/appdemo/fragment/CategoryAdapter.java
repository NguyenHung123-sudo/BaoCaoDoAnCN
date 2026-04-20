package com.example.appdemo.fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.R;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.Holder> {

    List<String> names;
    List<Integer> moneys;
    int total;

    public CategoryAdapter(List<String> names, List<Integer> moneys, int total) {
        this.names = names;
        this.moneys = moneys;
        this.total = total;
    }

    public class Holder extends RecyclerView.ViewHolder {

        ImageView imgIcon;
        TextView txtName, txtPercent, txtMoney;

        public Holder(View v) {
            super(v);

            imgIcon = v.findViewById(R.id.imgIcon);
            txtName = v.findViewById(R.id.txtName);
            txtPercent = v.findViewById(R.id.txtPercent);
            txtMoney = v.findViewById(R.id.txtMoney);
        }
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);

        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(Holder h, int i) {

        String name = names.get(i);
        int money = moneys.get(i);

        int percent = money * 100 / total;

        h.txtName.setText(name);
        h.txtPercent.setText(percent + "%");
        h.txtMoney.setText(money + " đ");

        if(name.equals("Cafe"))
            h.imgIcon.setImageResource(R.drawable.ic_cafe);

        else if(name.equals("Sức khỏe"))
            h.imgIcon.setImageResource(R.drawable.ic_health);

        else if(name.equals("Giải trí"))
            h.imgIcon.setImageResource(R.drawable.ic_entertainment);

        else
            h.imgIcon.setImageResource(R.drawable.ic_home);
    }

    @Override
    public int getItemCount() {
        return names.size();
    }
}