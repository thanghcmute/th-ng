package nhathongminh.com;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ControlActivity extends AppCompatActivity {

    // Khai báo biến giao diện
    private TextView tvOutdoorTemp, tvOutdoorHum, tvOutdoorStatus;
    private LinearLayout navBack, navLogout, navList;
    private LinearLayout btnLiving, btnBedroom, btnKitchen, btnRestroom, btnFrontYard, btnBackYard;

    // Khai báo biến Firebase
    private DatabaseReference smartHomeRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_control);

        initViews();
        setupFirebase();
        getOutdoorWeather();
        setupClickEvents();
    }

    private void initViews() {
        // Ánh xạ ID từ layout
        tvOutdoorTemp   = findViewById(R.id.tv_outdoor_temp);
        tvOutdoorHum    = findViewById(R.id.tv_outdoor_hum);
        tvOutdoorStatus = findViewById(R.id.tv_outdoor_status);

        navBack     = findViewById(R.id.nav_home_back);
        navLogout   = findViewById(R.id.nav_home_logout);
        navList     = findViewById(R.id.nav_home_list); // Nút này trước dùng cho AI, giờ để trống hoặc làm tính năng khác

        btnLiving    = findViewById(R.id.btn_room_living);
        btnBedroom   = findViewById(R.id.btn_room_bedroom);
        btnKitchen   = findViewById(R.id.btn_room_kitchen);
        btnRestroom  = findViewById(R.id.btn_room_restroom);
        btnFrontYard = findViewById(R.id.btn_room_frontyard);
        btnBackYard  = findViewById(R.id.btn_room_backyard);
    }

    private void setupFirebase() {
        // Kết nối tới node gốc SmartHome
        smartHomeRef = FirebaseDatabase.getInstance().getReference("SmartHome");
    }

    private void getOutdoorWeather() {
        // Lắng nghe dữ liệu cảm biến ngoài trời từ Firebase
        smartHomeRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    DataSnapshot outdoorSnap = snapshot.child("Sensors").child("Outdoor");

                    // Lấy dữ liệu và hiển thị (Kiểm tra null để tránh crash)
                    Object temp = outdoorSnap.child("Temp").getValue();
                    Object hum = outdoorSnap.child("Hum").getValue();

                    if (temp != null) tvOutdoorTemp.setText(temp + "°C");
                    if (hum != null) tvOutdoorHum.setText("Ẩm " + hum + "%");

                    tvOutdoorStatus.setText("✔ Đã cập nhật");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ControlActivity.this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupClickEvents() {
        // 1. Xử lý thanh điều hướng (Navigation)
        navLogout.setOnClickListener(v -> finish()); // Hoặc code đăng xuất
        navBack.setOnClickListener(v -> finish());

        // navList trước đây gọi Voice, giờ tạm thời không làm gì hoặc bạn có thể gán chức năng khác
        navList.setOnClickListener(v -> {
            Toast.makeText(ControlActivity.this, "Chức năng danh sách", Toast.LENGTH_SHORT).show();
        });

        // 2. Xử lý chuyển màn hình sang từng phòng
        btnLiving.setOnClickListener(v -> startActivity(new Intent(this, LivingActivity.class)));
        btnBedroom.setOnClickListener(v -> startActivity(new Intent(this, BedActivity.class)));
        btnKitchen.setOnClickListener(v -> startActivity(new Intent(this, KitchenActivity.class)));
        btnRestroom.setOnClickListener(v -> startActivity(new Intent(this, BathActivity.class)));
        btnFrontYard.setOnClickListener(v -> startActivity(new Intent(this, SantruocActivity.class)));
        btnBackYard.setOnClickListener(v -> startActivity(new Intent(this, SansauActivity.class)));
    }
}