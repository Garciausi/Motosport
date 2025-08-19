<?php
require_once 'conexion.php';

// Crear instancia de la clase Conexion
$db = new Conexion();

// Acceder a la conexión mysqli
$conn = $db->conn;

// Agregamos id_empleado al SELECT
$sql = "SELECT id_empleado, nombre, correo, telefono, usuario, contrasena FROM empleados WHERE id_cargo=2";

$result = mysqli_query($conn, $sql);

$empleados = array();

if ($result) {
    while ($row = mysqli_fetch_assoc($result)) {
        $empleados[] = $row;
    }
    echo json_encode($empleados);
} else {
    // En caso de error en la consulta, devuelve un JSON con el error
    echo json_encode(["error" => mysqli_error($conn)]);
}
?>
