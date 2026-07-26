import java.util.ArrayList;

public class ArbolBMas {

    // Atributos
    private final int orden;
    private NodoArbolBMas raiz;

    // Métodos
    // Constructor
    public ArbolBMas(int orden) {
        this.orden = orden;
        raiz = new NodoArbolBMas(true);
    }

    // Inserción de una llave junto con su dato en el árbol B+
    public void insertar(int clave, String dato) {
        // Se inserta primero de forma recursiva
        insertarRecursivo(this.raiz, clave, dato);

        // Se verifica si la raíz se desbordó
        if(this.raiz.getClaves().size() == orden) {
            NodoArbolBMas nuevaRaiz = new NodoArbolBMas(false);
            nuevaRaiz.getHijos().add(this.raiz);
            dividirHijo(nuevaRaiz, 0);
            this.raiz = nuevaRaiz;
        }
    }

    // Inserción recursiva de una llave y su dato
    // Permite que los nodos se desborden temporalmente y los divide al regresar de la recursión
    private void insertarRecursivo(NodoArbolBMas nodo, int llave, String dato) {
        int i = nodo.getClaves().size() - 1;

        if(nodo.esHoja()) {
            while(i >= 0 && llave < nodo.getClaves().get(i)) {
                i--;
            }
            // La clave y su dato se guardan en la misma posición para quedar paralelos
            nodo.getClaves().add(i + 1, llave);
            nodo.getDatos().add(i + 1, dato);
        } else {
            while(i >= 0 && llave < nodo.getClaves().get(i)) {
                i--;
            }
            i++;
            NodoArbolBMas hijo = nodo.getHijos().get(i);

            // Llamada recursiva para insertar la llave primero en el hijo correspondiente
            insertarRecursivo(hijo, llave, dato);

            // Evaluación de desbordamiento al retornar de la recursividad
            if(hijo.getClaves().size() == orden) {
                dividirHijo(nodo, i);
            }
        }
    }

    // Dividir un nodo que está lleno
    private void dividirHijo(NodoArbolBMas padre, int indice) {
        NodoArbolBMas nodoLleno = padre.getHijos().get(indice);
        NodoArbolBMas nuevoNodo = new NodoArbolBMas(nodoLleno.esHoja());
        int mitad = orden / 2;

        if (nodoLleno.esHoja()) {
            // En nodos hoja, se mantiene la llave media en ambos lados
            nuevoNodo.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(mitad, nodoLleno.getClaves().size())));
            nodoLleno.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(0, mitad)));

            // Los datos se reparten con los mismos índices que las claves para no perder el paralelismo
            nuevoNodo.setDatos(new ArrayList<>(nodoLleno.getDatos().subList(mitad, nodoLleno.getDatos().size())));
            nodoLleno.setDatos(new ArrayList<>(nodoLleno.getDatos().subList(0, mitad)));

            // Se enlazan las hojas para poder recorrerlas en orden
            nuevoNodo.setSiguiente(nodoLleno.getSiguiente());
            nodoLleno.setSiguiente(nuevoNodo);

            // El padre recibe como separador la primera llave del nuevo nodo
            int llaveMedia = nuevoNodo.getClaves().getFirst();
            padre.getClaves().add(indice, llaveMedia);
            padre.getHijos().add(indice + 1, nuevoNodo);
        }
        else {
            // En nodos internos, la llave media sube y se elimina del hijo
            int claveMedia = nodoLleno.getClaves().get(mitad);
            nuevoNodo.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(mitad + 1, nodoLleno.getClaves().size())));
            nodoLleno.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(0, mitad)));

            // Mover los hijos del nodo dividido
            nuevoNodo.setHijos(new ArrayList<>(nodoLleno.getHijos().subList(mitad + 1, nodoLleno.getHijos().size())));
            nodoLleno.setHijos(new ArrayList<>(nodoLleno.getHijos().subList(0, mitad + 1)));

            padre.getClaves().add(indice, claveMedia);
            padre.getHijos().add(indice + 1, nuevoNodo);
        }
    }

    // Impresión del árbol como parte de la interfaz pública del árbol
    public void imprimirArbol() {
        imprimirNodo(raiz, "", true);
    }

    // Impresión recursiva privada de los nodos a partir de uno inicial
    private void imprimirNodo(NodoArbolBMas nodo, String indentacion, boolean esUltimo) {
        System.out.println(indentacion + "+- " + (nodo.esHoja() ? "Hoja > " : "Interno > ") + nodo.getClaves());
        indentacion += esUltimo ? "   " : "|  ";
        for(int i = 0; i < nodo.getHijos().size(); i++) {
            imprimirNodo(nodo.getHijos().get(i), indentacion, i == (nodo.getHijos().size() - 1));
        }
    }

    // Búsqueda de un nodo como parte de la interfaz pública del árbol
    public boolean buscar(int llave) {
        return buscarNodo(raiz, llave);
    }

    // Búsqueda recursiva privada de un nodo a partir de uno inicial
    private boolean buscarNodo(NodoArbolBMas nodo, int llave) {
        int i = 0;
        while(i < nodo.getClaves().size() && llave > nodo.getClaves().get(i)) {
            i++;
        }
        if(i < nodo.getClaves().size() && llave == nodo.getClaves().get(i)) {
            return true;
        }
        if(nodo.esHoja()) {
            return false;
        } else {
            return buscarNodo(nodo.getHijos().get(i), llave);
        }
    }

    // Eliminación de una clave del árbol B+
    public void eliminar(int clave) {
        // Si la raíz es hoja y no contiene la clave, no hay nada que eliminar
        if(raiz.esHoja() && !raiz.getClaves().contains(clave)) {
            System.out.print("La clave no se encuentra en el arbol.\n");
            return;
        }

        // Se elimina de forma recursiva; el padre corrige el underflow al regresar
        eliminarRecursivo(this.raiz, clave);

        // Si la raíz interna quedó sin claves, su único hijo pasa a ser la nueva raíz
        if(!this.raiz.esHoja() && this.raiz.getClaves().isEmpty()) {
            this.raiz = this.raiz.getHijos().get(0);
        }
    }

    // Eliminación recursiva de una clave
    // En las hojas quita la clave y su dato; en los internos desciende y corrige el underflow al volver
    private void eliminarRecursivo(NodoArbolBMas nodo, int clave) {
        if(nodo.esHoja()) {
            // Se busca la clave dentro de la hoja
            int i = 0;
            while(i < nodo.getClaves().size() && clave > nodo.getClaves().get(i)) {
                i++;
            }
            // Si la clave existe se elimina junto con su dato en el mismo índice (paralelos)
            if(i < nodo.getClaves().size() && clave == nodo.getClaves().get(i)) {
                nodo.getClaves().remove(i);
                nodo.getDatos().remove(i);
            } else {
                System.out.print("La clave no se encuentra en el arbol.\n");
            }
        } else {
            // Se determina el hijo por el que hay que descender (igual que en el recorrido por rango)
            int i = 0;
            while(i < nodo.getClaves().size() && clave >= nodo.getClaves().get(i)) {
                i++;
            }
            NodoArbolBMas hijo = nodo.getHijos().get(i);

            // Llamada recursiva para eliminar la clave en el hijo correspondiente
            eliminarRecursivo(hijo, clave);

            // Al retornar de la recursividad se corrige el hijo si quedó en underflow
            if(hijo.getClaves().size() < minimoClaves(hijo)) {
                rebalancearHijo(nodo, i);
            }
        }
    }

    // Cantidad mínima de claves que debe tener un nodo que no es la raíz
    // Se deriva de cómo divide la inserción (desborda en "orden" y parte en "orden/2"):
    // una hoja dividida queda con orden/2 claves, y un nodo interno dividido queda con (orden-1)/2 claves
    // Por eso se usan dos mínimos distintos, para que el borrado sea coherente con la inserción
    private int minimoClaves(NodoArbolBMas nodo) {
        if(nodo.esHoja()) {
            return orden / 2;
        } else {
            return (orden - 1) / 2;
        }
    }

    // Rebalancear un hijo que quedó en underflow
    // Primero se intenta pedir prestado a un hermano y, si ninguno puede, se fusiona con un hermano adyacente
    private void rebalancearHijo(NodoArbolBMas padre, int indice) {
        // Hermano izquierdo: existe si el hijo no es el primero
        NodoArbolBMas hermanoIzq = (indice > 0) ? padre.getHijos().get(indice - 1) : null;
        // Hermano derecho: existe si el hijo no es el último
        NodoArbolBMas hermanoDer = (indice < padre.getHijos().size() - 1) ? padre.getHijos().get(indice + 1) : null;

        // a) Préstamo desde el hermano izquierdo si le sobran claves
        if(hermanoIzq != null && hermanoIzq.getClaves().size() > minimoClaves(hermanoIzq)) {
            prestarDeIzquierdo(padre, indice);
        }
        // b) Préstamo desde el hermano derecho si le sobran claves
        else if(hermanoDer != null && hermanoDer.getClaves().size() > minimoClaves(hermanoDer)) {
            prestarDeDerecho(padre, indice);
        }
        // c) Fusión con el hermano izquierdo si existe
        else if(hermanoIzq != null) {
            fusionar(padre, indice - 1);
        }
        // c) Fusión con el hermano derecho en caso de no tener hermano izquierdo
        else {
            fusionar(padre, indice);
        }
    }

    // Préstamo de una clave desde el hermano izquierdo hacia el hijo en underflow
    private void prestarDeIzquierdo(NodoArbolBMas padre, int indice) {
        NodoArbolBMas hijo = padre.getHijos().get(indice);
        NodoArbolBMas hermanoIzq = padre.getHijos().get(indice - 1);

        if(hijo.esHoja()) {
            // En hojas se mueve la última clave y su dato al inicio del hijo
            int ultimaClave = hermanoIzq.getClaves().remove(hermanoIzq.getClaves().size() - 1);
            String ultimoDato = hermanoIzq.getDatos().remove(hermanoIzq.getDatos().size() - 1);
            hijo.getClaves().add(0, ultimaClave);
            hijo.getDatos().add(0, ultimoDato);

            // La clave separadora del padre pasa a ser la primera clave del hijo
            padre.getClaves().set(indice - 1, hijo.getClaves().get(0));
        } else {
            // En internos la clave separadora baja al hijo y la clave del hermano sube al padre
            int claveSeparadora = padre.getClaves().get(indice - 1);
            hijo.getClaves().add(0, claveSeparadora);
            int claveHermano = hermanoIzq.getClaves().remove(hermanoIzq.getClaves().size() - 1);
            padre.getClaves().set(indice - 1, claveHermano);

            // El último hijo del hermano se mueve al inicio del hijo
            NodoArbolBMas hijoMovido = hermanoIzq.getHijos().remove(hermanoIzq.getHijos().size() - 1);
            hijo.getHijos().add(0, hijoMovido);
        }
    }

    // Préstamo de una clave desde el hermano derecho hacia el hijo en underflow
    private void prestarDeDerecho(NodoArbolBMas padre, int indice) {
        NodoArbolBMas hijo = padre.getHijos().get(indice);
        NodoArbolBMas hermanoDer = padre.getHijos().get(indice + 1);

        if(hijo.esHoja()) {
            // En hojas se mueve la primera clave y su dato al final del hijo
            int primeraClave = hermanoDer.getClaves().remove(0);
            String primerDato = hermanoDer.getDatos().remove(0);
            hijo.getClaves().add(primeraClave);
            hijo.getDatos().add(primerDato);

            // La clave separadora del padre pasa a ser la nueva primera clave del hermano derecho
            padre.getClaves().set(indice, hermanoDer.getClaves().get(0));
        } else {
            // En internos la clave separadora baja al hijo y la clave del hermano sube al padre
            int claveSeparadora = padre.getClaves().get(indice);
            hijo.getClaves().add(claveSeparadora);
            int claveHermano = hermanoDer.getClaves().remove(0);
            padre.getClaves().set(indice, claveHermano);

            // El primer hijo del hermano se mueve al final del hijo
            NodoArbolBMas hijoMovido = hermanoDer.getHijos().remove(0);
            hijo.getHijos().add(hijoMovido);
        }
    }

    // Fusión de dos hijos adyacentes del padre en uno solo
    // Se fusiona el hijo de la derecha (indice + 1) dentro del hijo de la izquierda (indice)
    private void fusionar(NodoArbolBMas padre, int indice) {
        NodoArbolBMas izquierdo = padre.getHijos().get(indice);
        NodoArbolBMas derecho = padre.getHijos().get(indice + 1);

        if(izquierdo.esHoja()) {
            // En hojas se unen claves y datos, y se conserva el enlace a la siguiente hoja
            izquierdo.getClaves().addAll(derecho.getClaves());
            izquierdo.getDatos().addAll(derecho.getDatos());
            izquierdo.setSiguiente(derecho.getSiguiente());
        } else {
            // En internos la clave separadora del padre baja entre las claves de los dos nodos
            izquierdo.getClaves().add(padre.getClaves().get(indice));
            izquierdo.getClaves().addAll(derecho.getClaves());
            izquierdo.getHijos().addAll(derecho.getHijos());
        }

        // Se quita del padre la clave separadora y el puntero al nodo absorbido
        padre.getClaves().remove(indice);
        padre.getHijos().remove(indice + 1);
    }

    // Recorrido por rango (Debe mostrar los datos correspondientes al rango recuperado.)
    // Desciende hasta la hoja de la clave y muestra hasta n elementos avanzando por las hojas enlazadas
    public void recorrerRango(int clave, int n) {
        // Se desciende desde la raíz hasta la hoja correspondiente a la clave
        NodoArbolBMas nodoActual = raiz;
        while(!nodoActual.esHoja()) {
            int i = 0;
            while(i < nodoActual.getClaves().size() && clave >= nodoActual.getClaves().get(i)) {
                i++;
            }
            nodoActual = nodoActual.getHijos().get(i);
        }

        // Se ubica el índice de la primera clave mayor o igual a la clave buscada
        int indice = 0;
        while(indice < nodoActual.getClaves().size() && clave > nodoActual.getClaves().get(indice)) {
            indice++;
        }

        // Se imprimen hasta n elementos avanzando por las hojas enlazadas
        int impresos = 0;
        while(nodoActual != null && impresos < n) {
            if(indice < nodoActual.getClaves().size()) {
                System.out.print("Clave: " + nodoActual.getClaves().get(indice) + " - Dato: " + nodoActual.getDatos().get(indice) + "\n");
                indice++;
                impresos++;
            } else {
                // Al agotar las claves de la hoja actual se pasa a la siguiente hoja
                nodoActual = nodoActual.getSiguiente();
                indice = 0;
            }
        }

        // Si no se imprimió ningún elemento, se avisa que el rango está vacío
        if(impresos == 0) {
            System.out.print("No hay elementos en ese rango.\n");
        }
    }
}