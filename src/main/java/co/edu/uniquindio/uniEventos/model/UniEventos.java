    package co.edu.uniquindio.uniEventos.model;
    
    import co.edu.uniquindio.uniEventos.controladores.VentanaCodigoActivacionControlador;
    import co.edu.uniquindio.uniEventos.exceptions.CampoObligatorioException;
    import co.edu.uniquindio.uniEventos.exceptions.CampoVacioException;
    import co.edu.uniquindio.uniEventos.utils.ArchivoUtils;
    import co.edu.uniquindio.uniEventos.utils.QRUtils;
    import javafx.event.Event;
    import javafx.fxml.FXMLLoader;
    import javafx.scene.Node;
    import javafx.scene.Parent;
    import javafx.scene.Scene;
    import javafx.scene.control.Alert;
    import javafx.stage.Modality;
    import javafx.stage.Stage;
    
    import lombok.Getter;
    import lombok.SneakyThrows;
    import lombok.extern.java.Log;

    import java.io.*;
    import java.security.SecureRandom;
    import java.time.LocalDate;
    import java.time.temporal.ChronoUnit;
    import java.util.*;
    
    import java.util.logging.FileHandler;
    import java.util.logging.SimpleFormatter;
    import java.util.regex.Pattern;
    
    import javax.mail.*;
    import javax.mail.internet.*;
    
    @Log
    @Getter
    public class UniEventos {
    
        private static UniEventos uniEventos;
    

        /**
         * Rutas de los archivos que almacenan los datos.
         */
        private static final String RUTA_CLIENTES = "src/main/resources/persistencia/clientes.ser";
        private static final String RUTA_EVENTOS = "src/main/resources/persistencia/eventos.ser";
        private static final String RUTA_LOCALIDADES = "src/main/resources/persistencia/localidades.ser";
        private static final String RUTA_CUPONES = "src/main/resources/persistencia/cupones.ser";
        private static final String RUTA_COMPRAS = "src/main/resources/persistencia/compras.ser";
        private static final String RUTA_FACTURAS = "src/main/resources/persistencia/facturas.ser";
        private static final String RUTA_ULTIMOEVENTO = "src/main/resources/persistencia/ultimoEvento.ser";

        private static ArrayList<Cliente> clientes;
        private static ArrayList<Cupon> cupones;
        private static ArrayList<Evento> eventos;
        private static ArrayList<Localidad> localidades;
        private static ArrayList<Compra> compras;
        private static ArrayList<Factura> facturas;
        private Cliente CLIENTE_SESION;

        public ArrayList<Cupon> enviarCupones(){
            return cupones;
        }
    
        public ArrayList<Evento> enviarEventos() {
            return eventos;
        }
    
        public UniEventos() {
            inicializarLogger();
            log.info("Se crea una nueva instancia de la aplicacion");
    
            this.clientes = new ArrayList<>();
            leerClientes();
            for (Cliente cliente : clientes) {
                System.out.println(cliente);
            }
    
            this.eventos = new ArrayList<>();
            leerEventos();
            for(Evento evento : eventos){
                System.out.println(evento);
            }
    
            this.localidades = new ArrayList<>();
            leerLocalidades();
            for(Localidad localidad : localidades){
                System.out.println(localidad);
            }
    
            this.compras = new ArrayList<>();
            leerCompras();
            for(Compra compra : compras){
                System.out.println(compra);
            }
    
            this.cupones = new ArrayList<>();
            leerCupones();
            for (Cupon cupon : cupones){
                System.out.println(cupon);
            }
    
            this.facturas = new ArrayList<>();
            leerFacturas();
            for (Factura factura : facturas){
                System.out.println(factura.toString());
            }
        }
    
        private void leerFacturas() {
            try {
                ArrayList<Factura> lista = (ArrayList<Factura>) ArchivoUtils.deserializarObjeto(RUTA_FACTURAS);
                if (lista != null) {
                    facturas = lista;
                }
            } catch (IOException | ClassNotFoundException e) {
                log.severe(e.getMessage());
            }
        }
    
        public void guardarCompra() {
            try {
                ArchivoUtils.serializarObjeto(RUTA_COMPRAS, compras);
            } catch (Exception e) {
                log.severe(e.getMessage());
            }
        }
    
        @SneakyThrows
        public void procesarCompra(Cliente cliente, Evento evento, Localidad localidad, int cantidad, Cupon cupon, boolean primeraCompra, boolean primerRegistro) throws IOException {
            double subtotal = localidad.getPrecio() * cantidad;
            double total = subtotal;
    
            if (primerRegistro && !primeraCompra) {
                total -= subtotal * 0.15;  // 15% de descuento por primer registro
                cliente.setPrimerRegistroRealizado(false);
            }
    
            if(primeraCompra && !primerRegistro){
                total -= subtotal * 0.10;
                cliente.setPrimerCompraRealizada(false);
            }
    
            if (cupon != null) {
                total -= subtotal * cupon.getPorcentaje() / 100;  // Descuento del cupón
            }
    
            reducirCapacidad(evento.getNombre(),localidad.getNombre(), cantidad);
    
            String codigoFactura = generarCodigoFactura();
            LocalDate fecha = LocalDate.now();
    
            Factura factura = Factura.builder().valor1(subtotal).valor2(total).fecha(fecha).codigoFactura(codigoFactura).build();
    
            // Generar la ruta del archivo QR
            String rutaQR = "/src/main/resources/facturas" + factura.getCodigoFactura() + ".png";
            QRUtils.generarQR(factura.toString(), rutaQR);
    
            System.out.println("Compra procesada. QR guardado en: " + rutaQR);
    
            Compra compra = Compra.builder()
                    .cliente(cliente)
                    .evento(evento)
                    .cantidad(cantidad)
                    .localidad(localidad)
                    .cupon(cupon)
                    .factura(factura)
                    .build();
    
            compras.add(compra);
            guardarCompra();
    
            // Actualizar el estado del cliente
            if (!primeraCompra && primerRegistro) {
                cliente.setPrimerCompraRealizada(true);
                enviarCupon10PorCorreo(cliente.getEmail());
            }
    
            for (Evento evento1 : eventos){
                for(Localidad localidad1: evento1.getLocalidad()){
                    System.out.println(localidad1.getNombre() + " " + localidad1.getCapacidad());
                }
            }

            ArchivoUtils.serializarObjeto(RUTA_EVENTOS,eventos);
            escribirCliente();
            escribirFactura();
            enviarCorreoConFactura(cliente, compra, rutaQR);
        }
    
        public void reducirCapacidad(String nombreEvento, String nombreLocalidad, int cantidad) {
            for (Evento evento : eventos) {
                if (evento.getNombre().equals(nombreEvento)) {
                    for (Localidad localidad : evento.getLocalidad()) {
                        if (localidad.getNombre().equals(nombreLocalidad)) {
                            int nuevaCapacidad = localidad.getCapacidad() - cantidad;
                            if (nuevaCapacidad < 0) {
                                throw new IllegalArgumentException("La capacidad no puede ser negativa");
                            } else {
                                localidad.setCapacidad(nuevaCapacidad);
                            }
                            return;
                        }
                    }
                }
            }
            // Si se llega aquí, no se encontró el evento o la localidad especificados
            throw new IllegalArgumentException("Evento o localidad no encontrados");
        }
    
        // Método para generar un código de factura
        public static String generarCodigoFactura() {
            return UUID.randomUUID().toString();
        }
    
        private void leerClientes() {
            try {
                ArrayList<Cliente> lista = (ArrayList<Cliente>) ArchivoUtils.deserializarObjeto(RUTA_CLIENTES);
                if (lista != null) {
                    clientes = lista;
                }
            } catch (IOException | ClassNotFoundException e) {
                log.severe(e.getMessage());
            }
        }
    
        private void leerCupones() {
            try {
                ArrayList<Cupon> lista = (ArrayList<Cupon>) ArchivoUtils.deserializarObjeto(RUTA_CUPONES);
                if (lista != null) {
                    cupones = lista;
                }
            } catch (IOException | ClassNotFoundException e) {
                log.severe(e.getMessage());
            }
        }
        private void leerEventos() {
            try {
                ArrayList<Evento> lista = (ArrayList<Evento>) ArchivoUtils.deserializarObjeto(RUTA_EVENTOS);
                if (lista != null) {
                    eventos = lista;
                }
            } catch (IOException | ClassNotFoundException e) {
                log.severe(e.getMessage());
            }
        }
        private void leerLocalidades() {
            try {
                ArrayList<Localidad> lista = (ArrayList<Localidad>) ArchivoUtils.deserializarObjeto(RUTA_LOCALIDADES);
                if (lista != null) {
                    localidades = lista;
                }
            } catch (IOException | ClassNotFoundException e) {
                log.severe(e.getMessage());
            }
        }
    
        private void inicializarLogger() {
            try {
                FileHandler fh = new FileHandler("logs.log", true);
                fh.setFormatter(new SimpleFormatter());
                log.addHandler(fh);
            } catch (IOException e) {
                log.severe(e.getMessage());
            }
        }
    
        public static UniEventos getInstance(){
            if(uniEventos == null){
                uniEventos = new UniEventos();
            }
            return uniEventos;
        }
    
        private void leerCompras() {
            try {
                ArrayList<Compra> lista = (ArrayList<Compra>) ArchivoUtils.deserializarObjeto(RUTA_COMPRAS);
                if (lista != null) {
                    compras = lista;
                }
            } catch (IOException | ClassNotFoundException e) {
                log.severe(e.getMessage());
            }
        }
    
        public static ArrayList<Compra> enviarCompras() {
            return compras;
        }
    
        public ArrayList<Cliente> enviarClientes() {
            return clientes;
        }
    
        public boolean registrarCliente(Cliente cliente) throws Exception {
    
            validarCampos(cliente);
    
            // Generar código aleatorio de activación
            String codigoActivacion = generarCodigoAleatorio();
    
            String asunto = "Código de confirmación de registro";
    
            // Guardar el código de activación en el cliente
            cliente.setCodigoActivacion(codigoActivacion);
    
            enviarCorreo(cliente.getEmail(), asunto, codigoActivacion);
    
            clientes.add(cliente);
    
            if (!cliente.isPrimerRegistroRealizado()) {
                enviarCupon15PorCorreo(cliente.getEmail());
                cliente.setPrimerRegistroRealizado(true);// Marcar el primer registro como realizado
            }
    
            // Aquí guardarías el cliente en una base de datos u otro medio de almacenamiento
            escribirCliente();
    
            log.info("Se ha registrado un nuevo usuario con identificacion: " + cliente.getCédula());
    
            return true;
        }
    
        private void enviarCupon15PorCorreo(String correoDestino) {
            String asunto = "¡Bienvenido a nuestra plataforma!";
            String mensaje = "Gracias por registrarte en nuestra plataforma. Como regalo de bienvenida, adjunto encontrarás un cupón que te otorga un 15% de descuento en tu próxima compra.";
            enviarCorreo(correoDestino, asunto, mensaje);
        }
    
        public void enviarCupon10PorCorreo(String correoDestino) {
            String asunto = "¡Gracias por tu primera compra!";
            String mensaje = "¡Felicidades por realizar tu primera compra en nuestra plataforma! Como agradecimiento, adjunto encontrarás un cupón que te otorga un 10% de descuento en tu próxima compra.";
            enviarCorreo(correoDestino, asunto, mensaje);
        }
    
        private static final String CARACTERES_CODIGO = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        private static final int LONGITUD_CODIGO = 8;
    
        // Método para generar un código aleatorio
        private String generarCodigoAleatorio() {
            SecureRandom random = new SecureRandom();
            StringBuilder sb = new StringBuilder(LONGITUD_CODIGO);
            for (int i = 0; i < LONGITUD_CODIGO; i++) {
                int randomIndex = random.nextInt(CARACTERES_CODIGO.length());
                sb.append(CARACTERES_CODIGO.charAt(randomIndex));
            }
            return sb.toString();
        }
    
    
        private void escribirCliente() {
            try {
                ArchivoUtils.serializarObjeto(RUTA_CLIENTES, clientes);
            } catch (Exception e) {
                log.severe(e.getMessage());
            }
        }
    
        private void escribirFactura() {
            try {
                ArchivoUtils.serializarObjeto(RUTA_FACTURAS, facturas);
            } catch (Exception e) {
                log.severe(e.getMessage());
            }
        }
    
        // Método para verificar las credenciales del usuario (correo y contraseña)
        public boolean verificarCredenciales(String correo, String contraseña) {
            for (Cliente cliente : clientes) {
                if (cliente.getEmail().equals(correo) && cliente.getContraseña().equals(contraseña)) {
                    CLIENTE_SESION = cliente;
                    return true; // Credenciales válidas
                }
            }
            return false; // Credenciales inválidas o usuario no encontrado
        }
    
        // Método para verificar el código de activación ingresado por el usuario
        public boolean verificarCodigoActivacion(String correo, String codigo) {
            for (Cliente cliente : clientes) {
                if (cliente.getEmail().equals(correo) && cliente.getCodigoActivacion().equals(codigo)) {
                    cliente.setValidado(true); // Marcar al cliente como validado
                    escribirCliente();
                    return true; // Código de activación correcto
                }
            }
            return false; // Código de activación incorrecto o usuario no encontrado
        }
    
        private void validarCampos(Cliente cliente) throws Exception {
            if (cliente.getCédula() == null || cliente.getCédula().isEmpty()) {
                throw new Exception("La cédula es obligatoria.");
            }
            if (cliente.getNombre() == null || cliente.getNombre().isEmpty()) {
                throw new Exception("El nombre es obligatorio.");
            }
            if (cliente.getNumero() == null || cliente.getNumero().isEmpty() || !esNumeroValido(cliente.getNumero())) {
                throw new Exception("El número es inválido.");
            }
            if (cliente.getEmail() == null || cliente.getEmail().isEmpty() || !esEmailValido(cliente.getEmail())) {
                throw new Exception("El email es inválido.");
            }
            if (cliente.getContraseña() == null || cliente.getContraseña().isEmpty() || cliente.getContraseña().length() < 6) {
                throw new Exception("La contraseña debe tener al menos 6 caracteres.");
            }
        }
    
        private boolean esNumeroValido(String numero) {
            return Pattern.matches("\\d{10}", numero);
        }
    
        private boolean esEmailValido(String email) {
            return Pattern.matches("^[A-Za-z0-9+_.-]+@(.+)$", email);
        }
    
        // Método para enviar correo electrónico con un código aleatorio
        public void enviarCorreo(String destinatario, String asunto, String mensaje) {
            final String username = "unieventos2024@gmail.com";
            final String password = "f o e n c g r f q c m a l y d o";
    
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");
    
            Session session = Session.getInstance(props,
                    new Authenticator() {
                        protected PasswordAuthentication getPasswordAuthentication() {
                            return new PasswordAuthentication(username, password);
                        }
                    });
    
            try {
                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(username));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
                message.setSubject(asunto);
                message.setText(mensaje);
    
                Transport.send(message);
            } catch (MessagingException e) {
                e.printStackTrace();
            }
        }
    
        public void enviarCorreoConFactura(Cliente cliente, Compra compra, String rutaQR) {
            String destinatario = cliente.getEmail();
            String asunto = "Factura de Compra - UniEventos";
            String mensaje = generarContenidoFactura(cliente, compra);
    
            enviarCorreo(destinatario, asunto, mensaje, rutaQR);
        }
    
        public void enviarCorreo(String destinatario, String asunto, String mensaje, String rutaQR) {
            final String username = "unieventos2024@gmail.com";
            final String password = "f o e n c g r f q c m a l y d o";
    
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");
    
            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });
    
            try {
                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(username));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
                message.setSubject(asunto);
    
                MimeBodyPart messageBodyPart = new MimeBodyPart();
                messageBodyPart.setText(mensaje);
    
                Multipart multipart = new MimeMultipart();
                multipart.addBodyPart(messageBodyPart);
    
                MimeBodyPart attachmentBodyPart = new MimeBodyPart();
                attachmentBodyPart.attachFile(new File(rutaQR));
                multipart.addBodyPart(attachmentBodyPart);
    
                message.setContent(multipart);
    
                Transport.send(message);
            } catch (MessagingException | IOException e) {
                e.printStackTrace();
            }
        }
    
        private String generarContenidoFactura(Cliente cliente, Compra compra) {
            StringBuilder sb = new StringBuilder();
            sb.append("Estimado/a ").append(cliente.getNombre()).append(",\n\n");
            sb.append("Gracias por su compra en UniEventos. A continuación, encontrará los detalles de su compra:\n\n");
            sb.append("Evento: ").append(compra.getEvento().getNombre()).append("\n");
            sb.append("Fecha: ").append(compra.getEvento().getFecha()).append("\n");
            sb.append("Localidad: ").append(compra.getLocalidad().getNombre()).append("\n");
            sb.append("Cantidad: ").append(compra.getCantidad()).append("\n");
            sb.append("Subtotal: ").append(compra.getFactura().getValor1()).append("\n");
            sb.append("Total: ").append(compra.getFactura().getValor2()).append("\n\n");
            sb.append("¡Esperamos que disfrute del evento!\n");
            sb.append("Atentamente,\n");
            sb.append("El equipo de UniEventos");
    
            return sb.toString();
        }
    
    
        public static ArrayList<Localidad> enviarLocalidades() {
            return localidades;
        }
    
        public void loadStage(String url, Event event) {
            try {
                ((Node) (event.getSource())).getScene().getWindow().hide();
                Parent root = FXMLLoader.load(Objects.requireNonNull(UniEventos.class.getResource(url)));
                Scene scene = new Scene(root);
                Stage newStage = new Stage();
                newStage.setScene(scene);
                newStage.show();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    
        public void mostrarMensaje(Alert.AlertType tipo, String mensaje) {
            Alert alert = new Alert(tipo);
            alert.setHeaderText(null);
            alert.setContentText(mensaje);
            alert.show();
        }
    
    
        public void crearCupon(String codigo, LocalDate inicio, LocalDate fin, String porcentaje) throws CampoObligatorioException, CampoVacioException, IOException {
            if (codigo == null || codigo.isEmpty() || verificarCodigo(codigo)) {
                throw new CampoVacioException("Es necesario ingresar el codigo del cupon");
            }
            if (inicio == null) {
                throw new CampoVacioException("Es necesario ingresar la fecha de inicio");
            }
            if (fin == null) {
                throw new CampoVacioException("Es necesario ingresar la fecha de finalizacion");
            }
            if (inicio.isAfter(fin)) {
                throw new CampoVacioException("Es necesario ingresar un rango de fechas validas");
            }
            if (porcentaje.isEmpty()) {
                throw new CampoVacioException("Es necesario ingresar el valor del cupon");
            }
    
            Cupon cupon = Cupon.builder()
                    .codigo(codigo)
                    .fechaInicio(inicio)
                    .fechaFin(fin)
                    .porcentaje(Float.parseFloat(porcentaje)).build();
            cupones.add(cupon);
            ArchivoUtils.serializarObjeto(RUTA_CUPONES, cupones);

            enviarCorreosClientes(cupon);
        }
    
        public void editarCupon(Cupon cuponEdicion, String codigo, LocalDate inicio, LocalDate fin, String porcentaje) throws CampoObligatorioException, CampoVacioException, IOException {
            if (codigo == null || codigo.isEmpty()) {
                throw new CampoVacioException("Es necesario ingresar el código del cupón");
            }
            if (inicio == null) {
                throw new CampoVacioException("Es necesario ingresar la fecha de inicio");
            }
            if (fin == null) {
                throw new CampoVacioException("Es necesario ingresar la fecha de finalización");
            }
            if (inicio.isAfter(fin)) {
                throw new CampoVacioException("El rango de fechas no es válido. La fecha de inicio no puede ser posterior a la fecha de finalización");
            }
            if (porcentaje.isEmpty()) {
                throw new CampoVacioException("Es necesario ingresar el valor del cupón");
            }
    
            for (Cupon cupon : cupones) {
                if (cupon.getCodigo().equals(cuponEdicion.getCodigo())) {
                    cupon.setCodigo(codigo);
                    cupon.setFechaInicio(inicio);
                    cupon.setFechaFin(fin);
                    cupon.setPorcentaje(Float.parseFloat(porcentaje));
                    break;
                }
            }
            ArchivoUtils.serializarObjeto(RUTA_EVENTOS, eventos);
        }

        private void enviarCorreosClientes(Cupon cupon) {
            for (Cliente cliente : clientes) {
                String destinatario = cliente.getEmail();
                String asunto = "Nuevo Cupón Disponible";
                String mensaje = "Hola " + cliente.getNombre() + ",\n\n"
                        + "Nos complace informarte que hemos creado un nuevo cupón para ti.\n\n"
                        + "Fecha de Inicio: " + cupon.getFechaInicio().toString() + "\n"
                        + "Fecha de Fin: " + cupon.getFechaFin().toString() + "\n"
                        + "Porcentaje de Descuento: " + cupon.getPorcentaje() + "%\n\n"
                        + "¡Aprovecha esta oferta exclusiva!\n\n"
                        + "Saludos,\n"
                        + "El equipo de UniEventos";

                enviarCorreo(destinatario, asunto, mensaje);
            }
        }

        public void enviarRecordatorios() {
            LocalDate hoy = LocalDate.now();
            LocalDate ultimaFechaEnvio = leerUltimaFechaEnvio();

            if (ultimaFechaEnvio != null && ultimaFechaEnvio.equals(hoy)) {
                // Si ya se enviaron correos hoy, no hacer nada
                System.out.println("Ya se enviaron recordatorios hoy.");
                return;
            }

            for (Compra compra : compras) {
                Evento evento = compra.getEvento();
                LocalDate fechaEvento = evento.getFecha();
                long diasRestantes = ChronoUnit.DAYS.between(hoy, fechaEvento);

                if (diasRestantes == 1) {  // Cambiado para verificar si falta exactamente un día
                    String email = compra.getCliente().getEmail();
                    String asunto = "Recordatorio de Evento: " + evento.getNombre();
                    String contenido = "Este es un recordatorio para el evento '" + evento.getNombre() +
                            "' que se llevará a cabo mañana, " + evento.getFecha() + ".\n\n" +
                            "¡No te lo pierdas!";
                    enviarCorreo(email, asunto, contenido);
                }
            }

            // Actualizar la última fecha de envío de correos
            escribirUltimaFechaEnvio(hoy);
        }

        // Método para leer la última fecha de envío de recordatorios
        private LocalDate leerUltimaFechaEnvio() {
            try (BufferedReader reader = new BufferedReader(new FileReader(RUTA_ULTIMOEVENTO))) {
                String fechaStr = reader.readLine();
                return LocalDate.parse(fechaStr);
            } catch (IOException | NullPointerException e) {
                return null; // Si no existe el archivo o hay un error, retornamos null
            }
        }

        // Método para escribir la fecha actual como la última fecha de envío de recordatorios
        private void escribirUltimaFechaEnvio(LocalDate fecha) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(RUTA_ULTIMOEVENTO))) {
                writer.write(fecha.toString());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    
        private boolean verificarCodigo(String codigo) {
            for (Cupon cupon : cupones){
                if(cupon.getCodigo().equals(codigo)){
                    return true;
                }
            }
            return false;
        }
    
        public void crearEvento(String nombre, String ciudad, LocalDate fecha, String descripcion, Tipo tipo, String imagen, String direccion, ArrayList<Localidad> localidades) throws CampoVacioException, CampoObligatorioException, IOException {
    
            if (nombre == null || nombre.isEmpty()) {
                throw new CampoVacioException("Es necesario ingresar el nombre del evento");
            }
            if (ciudad == null || ciudad.isEmpty()) {
                throw new CampoVacioException("Es necesario ingresar la ciudad del evento");
            }
            if (!fecha.isAfter(LocalDate.now())) {
                throw new CampoVacioException("Es necesario ingresar una fecha valida");
            }
            if (descripcion == null || descripcion.isEmpty()) {
                throw new CampoVacioException("Es necesario ingresar una descripcion del evento");
            }
            if (tipo == null) {
                throw new CampoVacioException("Es necesario ingresar el tipo de evento");
            }
            if (imagen == null || imagen.isEmpty()) {
                throw new CampoVacioException("Es necesario ingresar una direccion de imagen");
            }
            if (direccion == null || direccion.isEmpty()) {
                throw new CampoVacioException("Es necesario ingresar una direccion del evento");
            }
            if (localidades.isEmpty()) {
                throw new CampoVacioException("Es necesario ingresar las localidades del evento");
            }
    
            Evento evento = Evento.builder()
                    .nombre(nombre)
                    .ciudad(ciudad)
                    .direccion(direccion)
                    .descripcion(descripcion)
                    .fecha(fecha)
                    .imagen(imagen)
                    .localidad(localidades)
                    .tipo(tipo)
                    .build();
    
            eventos.add(evento);
            ArchivoUtils.serializarObjeto(RUTA_EVENTOS, eventos);
    
        }
    
        public void crearLocalidad(String nombre, String precio, String capacidad) throws CampoVacioException, CampoObligatorioException, IOException {
    
            if (nombre == null || nombre.isEmpty()) {
                throw new CampoVacioException("Es necesario ingresar el nombre del evento");
            }
            if (precio == null || precio.isEmpty() || Float.parseFloat(precio)<0) {
                throw new CampoObligatorioException("Es necesario ingresar un valor valido");
            }
            if (capacidad == null || capacidad.isEmpty() || Integer.parseInt(capacidad) < 0) {
                throw new CampoVacioException("Es necesario ingresar una cantidad valida de personas");
            }
    
            Localidad localidad = Localidad.builder()
                    .capacidad(Integer.parseInt(capacidad))
                    .precio(Float.parseFloat(precio))
                    .nombre(nombre).build();
    
            mostrarMensaje(Alert.AlertType.CONFIRMATION, "Localidad creada correctamente");
            localidades.add(localidad);
            ArchivoUtils.serializarObjeto(RUTA_LOCALIDADES, localidades);
    
        }
        public void eliminarCupon(Cupon cuponEliminar) throws IOException {
            Cupon cuponesAEliminar = null;
            for (Cupon cupon : cupones) {
                if (cupon.getCodigo().equals(cuponEliminar.getCodigo())) {
                    cuponesAEliminar = cupon;
                }
            }
            cupones.remove(cuponesAEliminar);
            ArchivoUtils.serializarObjeto(RUTA_CUPONES, cupones);
        }
    
        public void eliminarEvento(Evento selectedItem) throws CampoVacioException, IOException {
            Evento eventoEliminar = null;
            if(selectedItem == null){
                throw new CampoVacioException("No se selecciono un evento");
            }
            for (Evento evento : eventos){
                if(evento.getNombre().equals(selectedItem.getNombre())){
                   eventoEliminar = evento;
                }
            }
            eventos.remove(eventoEliminar);
            ArchivoUtils.serializarObjeto(RUTA_EVENTOS, eventos);
        }
    
        public boolean clienteValidado(String correo) {
            for (Cliente cliente : clientes) {
                if (cliente.getEmail().equals(correo) && cliente.isValidado()) {
                    return true;
                }
            }
            return false;
        }
    
        public void mostrarVentanaCodigoActivacion(String correo, Stage primaryStage) {
            try {
                // Cargar el archivo FXML de la ventana emergente
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ventanas/codigoActivacion.fxml"));
                Parent root = loader.load();
    
                // Obtener el controlador de la ventana emergente
                VentanaCodigoActivacionControlador controller = loader.getController();
                controller.setCorreo(correo); // Pasar el correo al controlador
    
                // Crear una nueva escena
                Scene scene = new Scene(root);
    
                // Crear una nueva ventana emergente (Stage)
                Stage stage = new Stage();
                stage.setTitle("Código de Activación");
                stage.setScene(scene);
    
                // Establecer modalidad para bloquear la ventana principal
                stage.initModality(Modality.WINDOW_MODAL);
                stage.initOwner(primaryStage);
    
                // Mostrar la ventana emergente
                stage.showAndWait();
    
                // Aquí puedes realizar acciones adicionales después de cerrar la ventana emergente, si es necesario
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    
        public List<Evento> enviarEventosAleatorios() {
            List<Evento> eventosAleatorios = new ArrayList<>(eventos);
            Collections.shuffle(eventosAleatorios);
            return eventosAleatorios;
        }
    
        public void eliminarCompra(Compra selectedItem) throws IOException {
            if (!selectedItem.getEvento().getFecha().isAfter(LocalDate.now())) {
                mostrarMensaje(Alert.AlertType.ERROR, "No se puede eliminar la compra, el evento ya finalizó");
            } else {
                Evento evento = selectedItem.getEvento();
                Localidad localidadSeleccionada = selectedItem.getLocalidad();
                for (Evento eventoIterado : eventos) {
                    if (eventoIterado.getNombre().equals(evento.getNombre())) {
                        ArrayList<Localidad> localidades = eventoIterado.getLocalidad();
                        for (Localidad localidad : localidades) {
                            if (localidad.getNombre().equals(localidadSeleccionada.getNombre())) {
                                int nuevaCapacidad = localidad.getCapacidad() + selectedItem.getCantidad();
                                localidad.setCapacidad(nuevaCapacidad);
                                compras.remove(selectedItem);
                                return;
                            }
                        }
                    }
                }
            }
    
            ArchivoUtils.serializarObjeto(RUTA_COMPRAS, compras);
            for (Compra compra: compras){
                System.out.println(compra.getCliente());
            }
        }
    
        public ArrayList<Compra> enviarComprasCliente() {
            ArrayList<Compra> comprasCliente = new ArrayList<>();
            for (Compra compra : compras){
                if(compra.getCliente().getCédula().equals(CLIENTE_SESION.getCédula())){
                    comprasCliente.add(compra);
                }
            }
            return comprasCliente;
        }

        public Cliente buscarClientePorCorreo(String correo) {
            for (Cliente cliente : clientes) {
                if (cliente.getEmail().equalsIgnoreCase(correo)) {
                    return cliente;
                }
            }
            return null;
        }
    }
