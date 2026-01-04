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

public class BedActivity extends AppCompatActivity {
    private ImageView btnBack;
    // Switch
    private Switch swLight, swAC;
    // TextView hiển thị chữ "Đang bật/Đang tắt"
    private TextView tvStatusLight, tvStatusFan;
    // Nhiệt độ
    private TextView tvTemp, tvHum;
    // Firebase References
    private DatabaseReference refSensors;
    private DatabaseReference refLight;
    private DatabaseReference refFan;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bed_room);

        // --- KẾT NỐI FIREBASE ---
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference("SmartHome");
        refSensors = rootRef.child("Sensors").child("Bed");
        refLight = rootRef.child("Control").child("Light").child("Bed");
        refFan = rootRef.child("Fan").child("Bed");

        initViews();
        listenToSensors();
        listenToDevices();
        setupControl();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        tvTemp = findViewById(R.id.tv_temp);
        tvHum = findViewById(R.id.tv_hum);

        // --- ÁNH XẠ ĐÈN ---
        swLight = findViewById(R.id.sw_light);
        tvStatusLight = findViewById(R.id.tv_status_light);
        // --- ÁNH XẠ QUẠT (Lưu ý ID là sw_ac) ---
        swAC = findViewById(R.id.sw_ac);
        tvStatusFan = findViewById(R.id.tv_status_fan);
        btnBack.setOnClickListener(v -> finish());
    }

    //  XỬ LÝ CẢM BIẾN
    private void listenToSensors() {
        refSensors.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Object tObj = snapshot.child("Temp").getValue();
                Object hObj = snapshot.child("Hum").getValue();

                if (tObj != null) {
                    String tempStr = tObj.toString();
                    tvTemp.setText(tempStr + "°C");

                    // Logic: > 30 độ tự bật Quạt
                    try {
                        double tempValue = Double.parseDouble(tempStr);
                        if (tempValue > 30) {
                            if (!swAC.isChecked()) {
                                refFan.setValue("ON");
                                Toast.makeText(BedActivity.this, "Nóng quá (>30°C)! Đã tự bật quạt", Toast.LENGTH_SHORT).show();
                            }
                        }
                    } catch (NumberFormatException e) { e.printStackTrace(); }
                } else {
                    tvTemp.setText("--°C");
                }

                if (hObj != null) tvHum.setText(hObj.toString() + "%");
                else tvHum.setText("--%");
            }
            @Override public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    //  XỬ LÝ TRẠNG THÁI (ĐỔI CHỮ MÀ KHÔNG TÔ MÀU ẢNH)
    private void listenToDevices() {
        // 1. Nghe Đèn
        refLight.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String status = snapshot.getValue(String.class);
                if (status != null) {
                    boolean isOn = status.equals("ON");
                    swLight.setChecked(isOn);

                    // Code Java tự động điền chữ "Đang bật" vào đây
                    if (isOn) {
                        tvStatusLight.setText("Đang bật");
                        tvStatusLight.setTextColor(ContextCompat.getColor(BedActivity.this, R.color.green_500));
                    } else {
                        tvStatusLight.setText("Đang tắt");
                        tvStatusLight.setTextColor(Color.GRAY);
                    }
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 2. Nghe Quạt
        refFan.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String status = snapshot.getValue(String.class);
                if (status != null) {
                    boolean isOn = status.equals("ON");
                    swAC.setChecked(isOn);

                    // Code Java tự động điền chữ "Đang bật" vào đây
                    if (isOn) {
                        tvStatusFan.setText("Đang bật");
                        tvStatusFan.setTextColor(ContextCompat.getColor(BedActivity.this, R.color.green_500));
                    } else {
                        tvStatusFan.setText("Đang tắt");
                        tvStatusFan.setTextColor(Color.GRAY);
                    }
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    // --- GỬI LỆNH ĐIỀU KHIỂN ---
    private void setupControl() {
        swLight.setOnClickListener(v -> refLight.setValue(swLight.isChecked() ? "ON" : "OFF"));
        swAC.setOnClickListener(v -> refFan.setValue(swAC.isChecked() ? "ON" : "OFF"));
    }
}