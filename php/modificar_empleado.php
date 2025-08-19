<?php
require_once 'conexion.php';

// Crear instancia de la clase Conexion
$db = new Conexion();

// Acceder a la conexión mysqli
$conn = $db->conn;

// Verificar si llegaron los datos
if(isset($_POST['id_empleado'], $_POST['id_cargo'], $_POST['nombre'], $_POST['correo'], $_POST['telefono'], $_POST['usuario'], $_POST['contrasena'])) {

    $id_empleado = $_POST['id_empleado'];
    $id_cargo = $_POST['id_cargo'];
    $nombre = $_POST['nombre'];
    $correo = $_POST['correo'];
    $telefono = $_POST['telefono'];
    $usuario = $_POST['usuario'];
    $contrasena = $_POST['contrasena'];

    // Preparamos la consulta
    $stmt = $conn->prepare("UPDATE empleados SET id_cargo=?, nombre=?, correo=?, telefono=?, usuario=?, contrasena=? WHERE id_empleado=?");

    // Verificar si se preparó bien
    if($stmt){
        // Vinculamos parámetros
        $stmt->bind_param("isssssi", $id_cargo, $nombre, $correo, $telefono, $usuario, $contrasena, $id_empleado);

        // Ejecutamos
        if($stmt->execute()){
            echo "Empleado modificado correctamente";
        } else {
            echo "Error al modificar: " . $stmt->error;
        }

        $stmt->close();
    } else {
        echo "Error al preparar la consulta: " . $conn->error;
    }

    $conn->close();

} else {
    echo "Faltan datos";
}
?>
