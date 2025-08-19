<?php
// Mostrar errores para debug (en desarrollo)
ini_set('display_errors', 1);
error_reporting(E_ALL);

require_once 'conexion.php';

$response = array();

if ($_SERVER['REQUEST_METHOD'] == 'POST') {

    if (
        isset($_POST['id_cargo']) &&
        isset($_POST['nombre']) &&
        isset($_POST['correo']) &&
        isset($_POST['telefono']) &&
        isset($_POST['usuario']) &&
        isset($_POST['contrasena'])
    ) {
        $db = new Conexion();

        $resultado = $db->createUser(
            $_POST['id_cargo'],
            $_POST['nombre'],
            $_POST['correo'],
            $_POST['telefono'],
            $_POST['usuario'],
            $_POST['contrasena']
        );

        if ($resultado === true) {
            echo "Empleado registrado correctamente";
        } else {
            $response['error'] = true;
            $response['message'] = $resultado;
            echo json_encode($response);
        }
    } else {
        $response['error'] = true;
        $response['message'] = "Faltan parámetros POST";
        echo json_encode($response);
    }

} else {
    $response['error'] = true;
    $response['message'] = "Metodo no permitido";
    echo json_encode($response);
}
?>
