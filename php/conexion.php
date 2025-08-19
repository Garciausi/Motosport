<?php
class Conexion {
    protected $dbhost = "localhost";
    protected $dbuser = "root";
    protected $dbpass = "";
    protected $dbname = "motosport";
    public $conn;
    public $lastError = ""; // 👈 para guardar el error

    public function __construct() {
        $this->conn = new mysqli($this->dbhost, $this->dbuser, $this->dbpass, $this->dbname);
        if ($this->conn->connect_error) {
            $this->lastError = $this->conn->connect_error;
            $this->conn = null; // 👈 muy importante
        } else {
            $this->conn->set_charset('utf8'); // 👈 para que devuelva caracteres bien
        }
    }

    public function getError() {
        return $this->lastError;
    }

    // EXISTENTE: crear usuario
    function createUser($id_cargo, $nombre, $correo, $telefono, $usuario, $contrasena) {
        $password = md5($contrasena);
        $stmt = $this->conn->prepare("INSERT INTO empleados (id_cargo, nombre, correo, telefono, usuario, contrasena)
                                      VALUES (?, ?, ?, ?, ?, ?)");
        if (!$stmt) {
            return "Error en prepare: " . $this->conn->error;
        }
        $stmt->bind_param("isssss", $id_cargo, $nombre, $correo, $telefono, $usuario, $password);
        if ($stmt->execute()) {
            $stmt->close();
            return true;
        } else {
            $error = "Error al insertar: " . $stmt->error;
            $stmt->close();
            return $error;
        }
    }

    // EXISTENTE: login
    function loginMyApp($usuario, $contrasena) {
        $password = md5($contrasena);
        $sqlselect = "SELECT id_empleado FROM empleados WHERE usuario = '$usuario' AND contrasena = '$password';";
        $resultado = mysqli_query($this->conn, $sqlselect);
        $dato = array();
        while ($fila = mysqli_fetch_assoc($resultado)) {
            $dato[] = $fila;
        }
        if ($resultado->num_rows > 0 ) {
            return true;
        } else {
            return false;
        }
    }
}
?>
