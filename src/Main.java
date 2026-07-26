import java.util.Scanner;

public class Main {

    // Punto de entrada del programa
    public static void main(String[] args) {
        // Se crea el árbol B+ y se muestra el menú de consola
        ArbolBMas arbol = new ArbolBMas(4);
        menu(arbol);
    }

    // Menú de consola para operar el árbol B+
    private static void menu(ArbolBMas arbol) {
        Scanner scanner = new Scanner(System.in);
        int opcion = 0;

        // El menú se repite hasta que el usuario elija salir
        do {
            System.out.print("\n--- Menu Arbol B+ ---\n");
            System.out.print("1. Insertar\n");
            System.out.print("2. Buscar\n");
            System.out.print("3. Recorrer rango\n");
            System.out.print("4. Imprimir arbol\n");
            System.out.print("5. Eliminar\n");
            System.out.print("6. Salir\n");
            System.out.print("Seleccione una opcion: ");
            opcion = scanner.nextInt();

            switch(opcion) {
                // Insertar una clave con su dato
                case 1:
                    System.out.print("Ingrese la clave: ");
                    int claveInsertar = scanner.nextInt();
                    System.out.print("Ingrese el dato: ");
                    String dato = scanner.next();
                    arbol.insertar(claveInsertar, dato);
                    System.out.print("Clave insertada correctamente.\n");
                    break;

                // Buscar una clave en el árbol
                case 2:
                    System.out.print("Ingrese la clave a buscar: ");
                    int claveBuscar = scanner.nextInt();
                    if(arbol.buscar(claveBuscar)) {
                        System.out.print("La clave si se encuentra en el arbol.\n");
                    } else {
                        System.out.print("La clave no se encuentra en el arbol.\n");
                    }
                    break;

                // Recorrer un rango a partir de una clave
                case 3:
                    System.out.print("Ingrese la clave inicial: ");
                    int claveRango = scanner.nextInt();
                    System.out.print("Ingrese la cantidad de elementos: ");
                    int n = scanner.nextInt();
                    arbol.recorrerRango(claveRango, n);
                    break;

                // Imprimir la estructura del árbol
                case 4:
                    arbol.imprimirArbol();
                    break;

                // Eliminar una clave del árbol
                case 5:
                    System.out.print("Ingrese la clave a eliminar: ");
                    int claveEliminar = scanner.nextInt();
                    arbol.eliminar(claveEliminar);
                    break;

                // Salir del programa
                case 6:
                    System.out.print("Saliendo del programa.\n");
                    break;

                default:
                    System.out.print("Opcion no valida.\n");
                    break;
            }
        } while(opcion != 6);

        scanner.close();
    }
}
