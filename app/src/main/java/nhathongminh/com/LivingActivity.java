package nhathongminh.com;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LivingActivity extends AppCompatActivity {

    // 1. Khai báo biến giao diện
    private ImageView btnBack;

    // Biến cho Cảm biến
    private TextView tvTemp, tvHum;

    // Biến cho Đèn
    private TextView tvStatusLight;
    private Switch swLight;

    // --- THÊM MỚI: Biến cho Quạt ---
    private TextView tvStatusFan;
    private Switch swFan;

    // 2. Khai báo đường dẫn Firebase
    private DatabaseReference refLight;   // Đèn
    private DatabaseReference refFan;     // --- THÊM MỚI: Quạt ---
    private DatabaseReference refSensors; // Cảm biến

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_living_room);

        // BƯỚC 1: KẾT NỐI FIREBASE
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference("SmartHome");

        // Nhánh Đèn: SmartHome -> Control -> Light -> Living
        refLight = rootRef.child("Control").child("Light").child("Living");

        // --- THÊM MỚI: Nhánh Quạt: SmartHome -> Control -> Fan -> Living ---
        refFan = rootRef.child("Fan").child("Living");

        // Nhánh Cảm biến: SmartHome -> Sensors -> Living
        refSensors = rootRef.child("Sensors").child("Living");

        // BƯỚC 2: ÁNH XẠ VIEW
        initViews();

        // BƯỚC 3: LẮNG NGHE DỮ LIỆU TỪ FIREBASE
        listenToSensors();
        listenToLight();
        listenToFan(); // --- THÊM MỚI: Hàm nghe quạt ---

        // BƯỚC 4: XỬ LÝ BẤM NÚT (GỬI LÊN FIREBASE)
        setupControlEvents();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_living);

        // Cảm biến
        tvTemp = findViewById(R.id.tv_living_temp);
        tvHum  = findViewById(R.id.tv_living_hum);

        // Đèn
        tvStatusLight = findViewById(R.id.tv_status_light);
        swLight = findViewById(R.id.sw_living_light);

        // --- THÊM MỚI: Quạt (Bạn cần kiểm tra ID bên file XML xem có đúng tên này không nhé) ---
        // Giả sử ID bên layout bạn đặt là sw_living_fan và tv_status_fan
        tvStatusFan = findViewById(R.id.tv_status_fan);
        swFan = findViewById(R.id.sw_living_fan);
    }

    //  HÀM 1: Đọc cảm biến
    private void listenToSensors() {
        refSensors.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Object tempVal = snapshot.child("Temp").getValue();
                Object humVal = snapshot.child("Hum").getValue();

                if (tempVal != null) tvTemp.setText(tempVal.toString() + "°C");
                else tvTemp.setText("--°C");

                if (humVal != null) tvHum.setText(humVal.toString() + "%");
                else tvHum.setText("--%");
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    //  HÀM 2: Đọc trạng thái Đèn
    private void listenToLight() {
        refLight.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String state = snapshot.getValue(String.class);
                if (state != null) {
                    if (state.equals("ON")) {
                        swLight.setChecked(true);
                        tvStatusLight.setText("Đang bật");
                        tvStatusLight.setTextColor(getResources().getColor(R.color.green_500));
                    } else {
                        swLight.setChecked(false);
                        tvStatusLight.setText("Đang tắt");
                        tvStatusLight.setTextColor(getResources().getColor(android.R.color.darker_gray));
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    // --- THÊM MỚI: HÀM 3: Đọc trạng thái Quạt ---
    private void listenToFan() {
        refFan.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String state = snapshot.getValue(String.class);
                if (state != null) {
                    if (state.equals("ON")) {
                        swFan.setChecked(true);
                        // Cập nhật text trạng thái quạt (nếu có)
                        if (tvStatusFan != null) {
                            tvStatusFan.setText("Đang bật");
                            tvStatusFan.setTextColor(getResources().getColor(R.color.green_500));
                        }
                    } else {
                        swFan.setChecked(false);
                        // Cập nhật text trạng thái quạt (nếu có)
                        if (tvStatusFan != null) {
                            tvStatusFan.setText("Đang tắt");
                            tvStatusFan.setTextColor(getResources().getColor(android.R.color.darker_gray));
                        }
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    // --- HÀM 4: Gửi lệnh điều khiển ---
    private void setupControlEvents() {
        // Nút Back
        btnBack.setOnClickListener(v -> finish());

        // 1. Sự kiện bấm công tắc Đèn
        swLight.setOnClickListener(v -> {
            if (swLight.isChecked()) refLight.setValue("ON");
            else refLight.setValue("OFF");
        });

        // 2. --- THÊM MỚI: Sự kiện bấm công tắc Quạt ---
        swFan.setOnClickListener(v -> {
            if (swFan.isChecked()) {
                refFan.setValue("ON"); // Gửi lệnh BẬT quạt lên Firebase
            } else {
                refFan.setValue("OFF"); // Gửi lệnh TẮT quạt lên Firebase
            }
        });
    }
}