package com.example.recyclerview;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerProduct;
    private TextView txtTotalProducts;
    private ArrayList<Product> productList;
    private ProductAdapter productAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerProduct = findViewById(R.id.recyclerProduct);
        txtTotalProducts = findViewById(R.id.txtTotalProducts);

        productList = new ArrayList<>();

        productList.add(new Product(
                "iPhone 15 Pro Max",
                "29.990.000đ",
                "Điện thoại cao cấp, hiệu năng mạnh, camera đẹp, phù hợp người dùng yêu thích Apple."
        ));

        productList.add(new Product(
                "Samsung Galaxy S24 Ultra",
                "27.990.000đ",
                "Màn hình sắc nét, hỗ trợ bút S-Pen, camera zoom xa và pin sử dụng lâu."
        ));

        productList.add(new Product(
                "Xiaomi 14 Ultra",
                "22.990.000đ",
                "Hiệu năng mạnh, sạc nhanh, thiết kế hiện đại, camera chất lượng cao."
        ));

        productList.add(new Product(
                "OPPO Reno 11",
                "9.990.000đ",
                "Thiết kế đẹp, camera selfie tốt, phù hợp học sinh sinh viên."
        ));

        productList.add(new Product(
                "Vivo V30",
                "10.990.000đ",
                "Máy mỏng nhẹ, pin ổn, chụp ảnh chân dung đẹp và dễ sử dụng."
        ));

        productList.add(new Product(
                "Realme C67",
                "5.990.000đ",
                "Giá tốt, pin khỏe, đáp ứng tốt các nhu cầu cơ bản hằng ngày."
        ));

        txtTotalProducts.setText("Tổng số sản phẩm: " + productList.size() + " | Hiển thị bằng RecyclerView");

        productAdapter = new ProductAdapter(this, productList);

        recyclerProduct.setLayoutManager(new LinearLayoutManager(this));
        recyclerProduct.setAdapter(productAdapter);
    }
}