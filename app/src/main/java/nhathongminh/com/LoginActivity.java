package nhathongminh.com;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LoginActivity extends AppCompatActivity {
    private EditText editUsername;
    private EditText editPassword;
    private Button btnLogin;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Thiết lập giao diện từ file XML đã tạo
        setContentView(R.layout.activity_login);

        // 1. Ánh xạ (tìm kiếm) các thành phần UI bằng ID
        editUsername = findViewById(R.id.edit_username);
        editPassword = findViewById(R.id.edit_password);
        btnLogin = findViewById(R.id.btn_login);

        // 2. Thiết lập sự kiện khi nhấn nút LOGIN
        btnLogin.setOnClickListener(v -> {
            // Lấy nội dung từ ô Tên đăng nhập và Mật khẩu
            String usernames = editUsername.getText().toString().trim();
            String passwords = editPassword.getText().toString().trim();

            // 3. Logic kiểm tra đăng nhập
            if (usernames.equals("Nguyen viet thang") && passwords.equals("hcmute")) {

                // Đăng nhập thành công
                Toast.makeText(LoginActivity.this, "Đăng nhập thành công! Chào mừng bạn đến với Smart Home.", Toast.LENGTH_SHORT).show();

                // Chuyển sang màn hình điều khiển (ControlActivity)
                Intent intent = new Intent(LoginActivity.this, ControlActivity.class);
                startActivity(intent);

                // Đóng Activity hiện tại để người dùng không thể nhấn Back quay lại màn hình Login
                finish();
            } else {
                // Đăng nhập thất bại
                Toast.makeText(LoginActivity.this, "Tên đăng nhập hoặc Mật khẩu không đúng. Vui lòng thử lại.", Toast.LENGTH_LONG).show();

                // (Tùy chọn) Xóa nội dung mật khẩu
                editPassword.setText("");
            }
        });
    }
}