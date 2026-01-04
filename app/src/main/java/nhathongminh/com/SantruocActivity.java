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

public class SantruocActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Switch swGate, swLight;
    private TextView tvStatusGate, tvStatusLight;
    private ImageView iconGate, iconLight;
    private DatabaseReference mRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_santruoc);

        // Kết nối Firebase
        mRef = FirebaseDatabase.getInstance().getReference("SmartHome/Control");

        initViews();
        listenToFirebase();
        setupEvents();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_front);

        // Cổng
        swGate = findViewById(R.id.sw_front_gate);
        tvStatusGate = findViewById(R.id.tv_status_gate);
        iconGate = findViewById(R.id.icon_gate);

        // Đèn
        swLight = findViewById(R.id.sw_front_light);
        tvStatusLight = findViewById(R.id.tv_status_light);
        iconLight = findViewById(R.id.icon_light_front);
    }

    private void listenToFirebase() {
        mRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // --- 1. XỬ LÝ CỔNG (Gate) ---
                    String gateState = snapshot.child("Door").getValue(String.class);
                    if (gateState != null) {
                        boolean isOpen = gateState.equals("ON");
                        swGate.setChecked(isOpen);

                        if (isOpen) {
                            tvStatusGate.setText("Đang MỞ");
                            // Chữ màu cam
                            tvStatusGate.setTextColor(ContextCompat.getColor(SantruocActivity.this, R.color.green_500));
                            // -> Ảnh Cổng hiện màu gốc
                        } else {
                            tvStatusGate.setText("Đang ĐÓNG");
                            // Chữ màu xám
                            tvStatusGate.setTextColor(Color.GRAY);
                        }
                    }

                    //2. XỬ LÝ ĐÈN (Light)
                    // Key đèn của bạn là "Fontyard"
                    String lightState = snapshot.child("Fontyard").getValue(String.class);
                    if (lightState != null) {
                        boolean isOn = lightState.equals("ON");
                        swLight.setChecked(isOn);

                        if (isOn) {
                            tvStatusLight.setText("Đang bật");
                            // Chữ màu xanh
                            tvStatusLight.setTextColor(ContextCompat.getColor(SantruocActivity.this, R.color.orange_500));
                            // -> Ảnh Đèn hiện màu gốc
                        } else {
                            tvStatusLight.setText("Đang tắt");
                            // Chữ màu xám
                            tvStatusLight.setTextColor(Color.GRAY);

                        }
                    }
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupEvents() {
        btnBack.setOnClickListener(v -> finish());

        // Gửi lệnh điều khiển
        swGate.setOnClickListener(v -> mRef.child("Door").setValue(swGate.isChecked() ? "ON" : "OFF"));
        swLight.setOnClickListener(v -> mRef.child("Light").child("Fontyard").setValue(swLight.isChecked() ? "ON" : "OFF"));
    }
}