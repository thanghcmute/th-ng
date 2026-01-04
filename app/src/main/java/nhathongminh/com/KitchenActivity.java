package nhathongminh.com;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat; // Thêm thư viện này để lấy màu chuẩn hơn

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class KitchenActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Switch swLight, swFan;
    private TextView tvStatusLight, tvStatusFan;
    private ImageView iconLight, iconFan;
    private TextView tvGasStatus;
    private ImageView iconGas;

    private DatabaseReference refSensors;
    private DatabaseReference refLight;
    private DatabaseReference refFan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kitchen_room);

        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference("SmartHome");
        refSensors = rootRef.child("Sensors").child("Kitchen");
        refLight = rootRef.child("Control").child("Light").child("Kitchen");
        refFan = rootRef.child("Fan").child("Kitchen");

        initViews();
        listenToSensors();
        listenToDevices();
        setupEvents();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_kitchen);

        // Ánh xạ Đèn
        swLight = findViewById(R.id.sw_kitchen_light);
        tvStatusLight = findViewById(R.id.tv_status_light);
        iconLight = findViewById(R.id.icon_light_kitchen);

        // Ánh xạ Quạt
        swFan = findViewById(R.id.sw_kitchen_fan);
        tvStatusFan = findViewById(R.id.tv_status_fan);
        iconFan = findViewById(R.id.icon_fan_kitchen);

        // Ánh xạ Gas
        tvGasStatus = findViewById(R.id.tv_gas_status);
        iconGas = findViewById(R.id.icon_gas);
    }

    //  XỬ LÝ CẢM BIẾN GAS
    private void listenToSensors() {
        refSensors.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer gasValue = snapshot.child("Gas").getValue(Integer.class);
                String statusText = snapshot.child("Status").getValue(String.class);

                if (gasValue != null) {
                    // LOGIC: Nếu Gas > 300 thì Cảnh báo + Tự bật Quạt
                    if (gasValue > 300) {
                        tvGasStatus.setText("NGUY HIỂM! (" + gasValue + ")");
                        tvGasStatus.setTextColor(Color.RED);

                        if (!swFan.isChecked()) {
                            refFan.setValue("ON");
                            Toast.makeText(KitchenActivity.this, "Cảnh báo Gas! Đã bật quạt hút.", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        // Trạng thái bình thường
                        tvGasStatus.setTextColor(Color.GREEN);
                        if (statusText != null) {
                            tvGasStatus.setText(statusText + " (" + gasValue + ")");
                        } else {
                            tvGasStatus.setText("An toàn (" + gasValue + ")");
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    // ĐỒNG BỘ NÚT BẤM
    private void listenToDevices() {
        // Nghe Đèn
        refLight.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String state = snapshot.getValue(String.class);
                if (state != null) {
                    boolean isOn = state.equals("ON");
                    swLight.setChecked(isOn);
                    updateLightUI(isOn);
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Nghe Quạt
        refFan.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String state = snapshot.getValue(String.class);
                if (state != null) {
                    boolean isOn = state.equals("ON");
                    swFan.setChecked(isOn);
                    updateFanUI(isOn);
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupEvents() {
        btnBack.setOnClickListener(v -> finish());
        swLight.setOnClickListener(v -> refLight.setValue(swLight.isChecked() ? "ON" : "OFF"));
        swFan.setOnClickListener(v -> refFan.setValue(swFan.isChecked() ? "ON" : "OFF"));
    }

    //  CẬP NHẬT GIAO DIỆN
    private void updateLightUI(boolean isOn) {
        if (isOn) {
            tvStatusLight.setText("Đang bật");
            // Lấy màu cam từ colors.xml
            tvStatusLight.setTextColor(ContextCompat.getColor(this, R.color.green_500));

        } else {
            tvStatusLight.setText("Đang tắt");
            tvStatusLight.setTextColor(Color.GRAY);
        }
    }

    private void updateFanUI(boolean isOn) {
        if (isOn) {
            tvStatusFan.setText("Đang bật");
            tvStatusFan.setTextColor(ContextCompat.getColor(this, R.color.green_500));

        } else {
            tvStatusFan.setText("Đang tắt");
            tvStatusFan.setTextColor(Color.GRAY);
        }
    }
}