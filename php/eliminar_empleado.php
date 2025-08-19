<?php
require_once 'conexion.php';

// Crear instancia de la clase Conexion
$db = new Conexion();

// Acceder a la conexión mysqli
$conn = $db->conn;

// Verificar si llegó el id_empleado
if(isset($_POST['id_empleado'])) {
    $id_empleado = $_POST['id_empleado'];

    // Preparamos la consulta
    $stmt = $conn->prepare("DELETE FROM empleados WHERE id_empleado=?");

    if($stmt) {
        // Vinculamos el parámetro
        $stmt->bind_param("i", $id_empleado);

        // Ejecutamos
        if($stmt->execute()) {
            echo "Empleado eliminado correctamente";
        } else {
            echo "Error al eliminar: " . $stmt->error;
        }

        $stmt->close();
    } else {
        echo "Error al preparar la consulta: " . $conn->error;
    }

    $conn->close();

} else {
    echo "Falta el id_empleado";
}
?>
