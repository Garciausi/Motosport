<?php
require_once 'conexion.php';

$response = array();
if($_SERVER['REQUEST_METHOD']=='POST'){
    if(isset($_POST['imagen']) and
        isset($_POST['names']) and
            isset($_POST['apellidos']) and
                isset($_POST['edad']) and
                    isset($_POST['username']) and
                        isset($_POST['pass']))
    {
        $db = new conexion();

        if($db->createUser(
            $_POST['imagen'],
            $_POST['names'],
            $_POST['apellidos'],
            $_POST['edad'],
            $_POST['username'],
            $_POST['pass']
        )){
            echo "Datos insertados";
        }else{
            $response['error'] = true;
            $response['message'] = "No se puede insrtar";
        }
    }else{
    $response['error'] = true;
    $response['message']= "PHP is OK";

}
echo json_encode($response);
}

?>









// este va en el archivo de conexion pero es para registrar productos



<?php
class conexion{

protected $dbhost = "localhost";
    protected $dbuser = "root";
    protected $dbpass = "";
    protected $dbname = "motosport";
    protected $dato; 
    public $conn;

    public function _construct(){
        $this->conn = new mysqli($this->dbhost, $this->dbuser, $this->dbpass, $this->dbname);

        // Verificar si hay errores de conexión
        if ($this->conn->connect_error) {
            die("Error de conexión: " . $this->conn->connect_error);
        }
    }

/* CREAR - Nuevo Usuario*/
    function createUser($imagen, $names, $apellidos, $edad, $username, $pass){
       
        $urlImg = "usersImg/$username.png";
        $actualpatch = "http://localhost/php/$urlImg";

        $password = md5($pass);
        
        $sql = "INSERT INTO usuarios (id_user, imagen, noms, apellidos, edad, user, pass) VALUES (NULL, '$actualpatch', '$names', '$apellidos', '$edad', '$username', '$password')";
       
        
        if ($this->conn->query($sql) === TRUE) {

            file_put_contents($urlImg, base64_decode($imagen));

            return true;
            
        } else {
            return false;
            echo "Error: " . $sql . "<br>" . $this->conn->error;
               }
            
            }


    }

    ?>