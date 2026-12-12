import java.util.Scanner;

public class SistemaReservaVuelos {

    // Constantes del sistema (Restricciones a, b y d)
    static final int ASIENTOS_TOTALES = 92;
    static final int HORAS_MIN_ANTICIPACION = 2;
    static final int HORAS_MAX_ANTICIPACION = 720; // 30 días
    static final int MAX_MALETAS = 2;
    static final double PESO_MAX_POR_MALETA = 23.0; // en kg

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int asientosDisponibles = ASIENTOS_TOTALES;
        int opcion;

        // Estructura de repetición (do-while) para el menú principal
        do {
            mostrarMenu();
            opcion = leerEntero(scanner, "Seleccione una opción: ");

            // Estructura de selección (switch) para navegar por el menú
            switch (opcion) {
                case 1:
                    asientosDisponibles = procesarReserva(scanner, asientosDisponibles);
                    break;
                case 2:
                    System.out.println("\nAsientos disponibles actualmente: " 
                            + asientosDisponibles + " de " + ASIENTOS_TOTALES);
                    break;
                case 3:
                    System.out.println("\nGracias por usar el sistema de reservas.");
                    break;
                default:
                    System.out.println("\nOpción no válida. Intente nuevamente.");
            }
        } while (opcion != 3);

        scanner.close();
    }

    // Función para mostrar el menú de opciones
    public static void mostrarMenu() {
        System.out.println("\n=== SISTEMA DE RESERVA DE VUELOS ===");
        System.out.println("1. Realizar una reserva");
        System.out.println("2. Consultar asientos disponibles");
        System.out.println("3. Salir");
    }

    // Función principal que coordina el proceso de reserva
    public static int procesarReserva(Scanner sc, int asientosDisponibles) {
        // Restricción a: Verificar disponibilidad de asientos
        if (asientosDisponibles <= 0) {
            System.out.println("\nLo sentimos, no hay asientos disponibles en este vuelo.");
            return asientosDisponibles;
        }

        // Restricción b: Validar el tiempo permitido para reservar
        System.out.println("\n--- Validación de tiempo de reserva ---");
        int horasAnticipacion = leerEntero(sc, "Ingrese las horas de anticipación antes del vuelo: ");
        if (!validarTiempoReserva(horasAnticipacion)) {
            System.out.println("Reserva rechazada: debe realizarse entre " 
                    + HORAS_MIN_ANTICIPACION + " y " + HORAS_MAX_ANTICIPACION 
                    + " horas antes del vuelo.");
            return asientosDisponibles;
        }

        // Solicitud de datos principales del pasajero
        System.out.println("\n--- Datos del Pasajero ---");
        System.out.print("Nombre completo: ");
        String nombre = sc.nextLine().trim();
        System.out.print("Número de cédula o pasaporte: ");
        String documento = sc.nextLine().trim();
        System.out.print("Correo electrónico: ");
        String correo = sc.nextLine().trim();

        // Restricción c: Determinar la ruta según el tipo de boleto
        System.out.println("\n--- Selección de Boleto ---");
        System.out.println("1. Económico");
        System.out.println("2. Ejecutivo");
        System.out.println("3. Primera Clase");
        int tipoBoleto = leerEntero(sc, "Elija el tipo de boleto (1-3): ");

        while (tipoBoleto < 1 || tipoBoleto > 3) {
            System.out.println("Tipo de boleto inválido.");
            tipoBoleto = leerEntero(sc, "Elija el tipo de boleto (1-3): ");
        }

        String nombreBoleto = obtenerNombreBoleto(tipoBoleto);
        String ruta = determinarRuta(tipoBoleto);

        // Restricción d: Validar cantidad y peso del equipaje
        System.out.println("\n--- Registro de Equipaje ---");
        double pesoTotalEquipaje = registrarYValidarEquipaje(sc);
        if (pesoTotalEquipaje < 0) {
            System.out.println("Reserva cancelada por incumplir las políticas de equipaje.");
            return asientosDisponibles;
        }

        // Si todas las validaciones pasan, se descuenta un asiento y se muestra el resumen
        asientosDisponibles--;
        int numeroAsiento = ASIENTOS_TOTALES - asientosDisponibles;
        mostrarResumen(nombre, documento, correo, nombreBoleto, ruta, numeroAsiento, pesoTotalEquipaje);

        return asientosDisponibles;
    }

    // Restricción b: Función con estructura de selección (if-else)
    public static boolean validarTiempoReserva(int horas) {
        return horas >= HORAS_MIN_ANTICIPACION && horas <= HORAS_MAX_ANTICIPACION;
    }

    // Restricción c: Función con switch para asignar ruta según tipo de boleto
    public static String determinarRuta(int tipoBoleto) {
        switch (tipoBoleto) {
            case 1:
                return "Ruta Nacional (Manta - Quito)";
            case 2:
                return "Ruta Regional (Quito - Bogotá)";
            case 3:
                return "Ruta Internacional (Guayaquil - Madrid)";
            default:
                return "Ruta no definida";
        }
    }

    public static String obtenerNombreBoleto(int tipoBoleto) {
        switch (tipoBoleto) {
            case 1: return "Económico";
            case 2: return "Ejecutivo";
            case 3: return "Primera Clase";
            default: return "Desconocido";
        }
    }

    // Restricción d: Función con selección (if) y repetición (for) para equipaje
    public static double registrarYValidarEquipaje(Scanner sc) {
        int cantidadMaletas = leerEntero(sc, "Cantidad de maletas a llevar (máximo " + MAX_MALETAS + "): ");

        if (cantidadMaletas < 0 || cantidadMaletas > MAX_MALETAS) {
            System.out.println("Error: solo se permiten entre 0 y " + MAX_MALETAS + " maletas.");
            return -1;
        }

        double pesoTotal = 0;
        for (int i = 1; i <= cantidadMaletas; i++) {
            double peso = leerDecimal(sc, "Ingrese el peso en kg de la maleta #" + i 
                    + " (máx. " + PESO_MAX_POR_MALETA + " kg): ");

            if (peso <= 0 || peso > PESO_MAX_POR_MALETA) {
                System.out.println("Error: la maleta #" + i + " excede el límite de " 
                        + PESO_MAX_POR_MALETA + " kg o tiene un peso inválido.");
                return -1;
            }
            pesoTotal += peso;
        }
        return pesoTotal;
    }

    // Función para imprimir el comprobante final
    public static void mostrarResumen(String nombre, String documento, String correo,
                                      String boleto, String ruta, int asiento, double pesoEquipaje) {
        System.out.println("\n=== RESERVA CONFIRMADA ===");
        System.out.println("Pasajero: " + nombre + " (" + documento + ")");
        System.out.println("Correo: " + correo);
        System.out.println("Tipo de boleto: " + boleto);
        System.out.println("Ruta asignada: " + ruta);
        System.out.println("Asiento asignado: #" + asiento);
        System.out.println("Peso total de equipaje: " + pesoEquipaje + " kg");
    }

    // Funciones auxiliares con bucle while para evitar errores si el usuario escribe texto
    public static int leerEntero(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor ingrese un número entero.");
            }
        }
    }

    public static double leerDecimal(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor ingrese un número válido.");
            }
        }
    }
}