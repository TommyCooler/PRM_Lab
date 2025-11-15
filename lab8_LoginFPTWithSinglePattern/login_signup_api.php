<?php
// Thông tin kết nối database
$servername = "localhost"; 
$username = "user_mobile1"; 
$password = "123456789"; 
$dbname = "fpt_mobile_demo";

// Tạo kết nối
$conn = new mysqli($servername, $username, $password, $dbname);

// Kiểm tra kết nối
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

// Lấy dữ liệu từ yêu cầu
$action = $_POST['action'] ?? '';
$username = $_POST['acc_kh'] ?? '';
$password = $_POST['pass_kh'] ?? '';
$repassword = $_POST['repass_kh'] ?? '';

// Xử lý đăng nhập
if ($action === 'login') {
    $sql = "SELECT * FROM kh_tbl WHERE acc_kh = ? AND pass_kh = ?";
    $stmt = $conn->prepare($sql);
    $stmt->bind_param("ss", $username, $password);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($result->num_rows > 0) {
        echo json_encode(['status' => 'success', 'message' => 'Login successful']);
    } else {
        echo json_encode(['status' => 'error', 'message' => 'Invalid username or password']);
    }
}

// Xử lý đăng ký
elseif ($action === 'register') {
    // Kiểm tra mật khẩu
    if ($password !== $repassword) {
        echo json_encode(['status' => 'error', 'message' => 'Passwords do not match']);
        exit;
    }

    // Kiểm tra xem tên đăng nhập đã tồn tại chưa
    $sql = "SELECT * FROM kh_tbl WHERE acc_kh = ?";
    $stmt = $conn->prepare($sql);
    $stmt->bind_param("s", $username);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($result->num_rows > 0) {
        echo json_encode(['status' => 'error', 'message' => 'Username already exists']);
    } else {
        // Thực hiện đăng ký
        $sql = "INSERT INTO kh_tbl (acc_kh, pass_kh) VALUES (?, ?)";
        $stmt = $conn->prepare($sql);
        $stmt->bind_param("ss", $username, $password);

        if ($stmt->execute()) {
            echo json_encode(['status' => 'success', 'message' => 'Registration successful']);
        } else {
            echo json_encode(['status' => 'error', 'message' => 'Registration failed']);
        }
    }
} else {
    echo json_encode(['status' => 'error', 'message' => 'Invalid action']);
}

// Đóng kết nối
$stmt->close();
$conn->close();
?>
