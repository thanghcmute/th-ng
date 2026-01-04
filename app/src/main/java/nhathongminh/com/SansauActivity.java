package nhathongminh.com;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SansauActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Switch swPump, swLight;
    private TextView tvStatusPump, tvStatusLight;
    private DatabaseReference mRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sansau);

        // Kết nối đến nút cha: SmartHome/Control
        mRef = FirebaseDatabase.getInstance().getReference("SmartHome/Control");

        initViews();
        setupEvents();
        listenToFirebase();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_backyard);
        swPump = findViewById(R.id.sw_back_pump);
        tvStatusPump = findViewById(R.id.tv_status_pump);
        swLight = findViewById(R.id.sw_back_light);
        tvStatusLight = findViewById(R.id.tv_status_light);
    }

    private void listenToFirebase() {
        mRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // 1. GIÀN PHƠI (Nằm ngay dưới Control)
                    // Đường dẫn: SmartHome/Control/Clothes
                    String pumpVal = snapshot.child("Clothes").getValue(String.class);
                    updateUI(swPump, tvStatusPump, pumpVal);

                    // 2. ĐÈN SÂN SAU (Nằm trong thư mục Light)
                    // Đường dẫn: SmartHome/Control/Light/Backyard
                    // SỬA LẠI DÒNG NÀY CHO ĐÚNG CẤU TRÚC ẢNH:
                    String lightVal = snapshot.child("Light").child("Backyard").getValue(String.class);

                    updateUI(swLight, tvStatusLight, lightVal);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SansauActivity.this, "Lỗi kết nối!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(Switch sw, TextView tv, String value) {
        if (value != null) {
            boolean isOn = value.equals("ON");

            // Chỉ cập nhật nếu trạng thái khác nhau để tránh loop
            if (sw.isChecked() != isOn) {
                sw.setChecked(isOn);
            }

            if (isOn) {
                tv.setText("Đang bật");
                tv.setTextColor(Color.GREEN);
            } else {
                tv.setText("Đang tắt");
                tv.setTextColor(Color.GRAY);
            }
        }
    }

    private void setupEvents() {
        btnBack.setOnClickListener(v -> finish());

        swPump.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                mRef.child("Clothes").setValue(isChecked ? "ON" : "OFF");
            }
        });

        swLight.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                // Ghi vào đúng thư mục Light/Backyard
                mRef.child("Light").child("Backyard").setValue(isChecked ? "ON" : "OFF");
            }
        });
    }
}