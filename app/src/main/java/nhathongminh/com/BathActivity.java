package nhathongminh.com;

import android.graphics.Color;
import android.os.Bundle;
import android.service.controls.Control;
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

public class BathActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Switch swLight;
    private TextView tvStatusLight;
    private ImageView iconLight;

    private DatabaseReference refLight;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bath_room);

        //  KẾT NỐI FIREBASE
        // Đường dẫn: SmartHome ->Control-> light -> Bath

        refLight = FirebaseDatabase.getInstance().getReference("SmartHome").child("Control").child("Light").child("Bath");
        initViews();
        listenToFirebase();
        setupEvents();
    }

    private void initViews() {
        // Đảm bảo ID trùng với file XML bạn vừa sửa
        btnBack = findViewById(R.id.btn_back_restroom);
        swLight = findViewById(R.id.sw_restroom_light);
        tvStatusLight = findViewById(R.id.tv_status_light);
        iconLight = findViewById(R.id.icon_light_restroom);
    }

    private void listenToFirebase() {
        refLight.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String state = snapshot.getValue(String.class);

                if (state != null) {
                    boolean isOn = state.equals("ON");
                    swLight.setChecked(isOn);

                    //  CẬP NHẬT GIAO DIỆN
                    if (isOn) {
                        tvStatusLight.setText("Đang bật");
                        // Chữ màu xanh
                        tvStatusLight.setTextColor(ContextCompat.getColor(BathActivity.this, R.color.green_500));
                    } else {
                        tvStatusLight.setText("Đang tắt");
                        // Chữ màu xám
                        tvStatusLight.setTextColor(Color.GRAY);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(BathActivity.this, "Lỗi kết nối!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupEvents() {
        btnBack.setOnClickListener(v -> finish());

        swLight.setOnClickListener(v -> {
            if (swLight.isChecked()) {
                refLight.setValue("ON");
            } else {
                refLight.setValue("OFF");
            }
        });
    }
}