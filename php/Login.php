<?php
require_once 'conexion.php';

$response = array('success' => false, 'error' => '');

if (isset($_POST['usuario']) && isset($_POST['contrasena'])) {
    $usuario = $_POST['usuario'];
    $contrasena = $_POST['contrasena'];

    $db = new Conexion();
    $conn = $db->conn;

    if (!$conn) {
        $response['error'] = "Error de conexión a la base de datos.";
    } else {
        // Hashear la contraseña con MD5 antes de comparar
        $passHashed = md5($contrasena);

        $stmt = $conn->prepare("SELECT id_empleado, id_cargo FROM empleados WHERE usuario = ? AND contrasena = ?");
        if ($stmt) {
            $stmt->bind_param("ss", $usuario, $passHashed);
            $stmt->execute();
            $result = $stmt->get_result();

            if ($row = $result->fetch_assoc()) {
                $response['success'] = true;
                $response['id_empleado'] = $row['id_empleado'];
                $response['id_cargo'] = $row['id_cargo'];
            } else {
                $response['error'] = "Usuario o contraseña incorrectos.";
            }
            $stmt->close();
        } else {
            $response['error'] = "Error en la consulta SQL.";
        }
    }
} else {
    $response['error'] = "Parámetros no recibidos.";
}

header('Content-Type: application/json');
echo json_encode($response);
?>
