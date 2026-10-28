package la04;

import java.util.concurrent.atomic.DoubleAdder;

import static la04.EjemploNumeroPI.f;

// ===========================================================================
class EjemploNumeroPI {
// ===========================================================================

  // -------------------------------------------------------------------------
  public static void main( String args[] ) {
    long                        numRectangulos;
    double                      baseRectangulo, x, suma, pi;
    int                         numHebras;
    long                        t1, t2;
    double                      tSec, tPar;
    Acumula                     a;
    DoubleAdder                 aAtomic;

    // Comprobacion de los argumentos de entrada.
    if( args.length != 2 ) {
      System.out.println( "ERROR: numero de argumentos incorrecto.");
      System.out.println( "Uso: java programa <numHebras> <numRectangulos>" );
      System.exit( -1 );
    }
    try {
      numHebras      = Integer.parseInt( args[ 0 ] );
      numRectangulos = Long.parseLong( args[ 1 ] );
      if( ( numHebras <= 0 ) || ( numRectangulos <= 0 ) ) {
        System.err.print( "Uso: [ java programa <numHebras> <n> ] " );
        System.err.println( "donde ( numHebras > 0 ) y ( numRectangulos > 0 )" );
        System.exit( -1 );
      }
    } catch( NumberFormatException ex ) {
      numHebras      = -1;
      numRectangulos = -1;
      System.out.println( "ERROR: Numeros de entrada incorrectos." );
      System.exit( -1 );
    }

    System.out.println();
    System.out.println( "Calculo del numero PI mediante integracion." );

    //
    // Calculo del numero PI de forma secuencial.
    //
    System.out.println();
    System.out.println( "Inicio del calculo secuencial." );
    t1 = System.nanoTime();
    baseRectangulo = 1.0 / ( ( double ) numRectangulos );
    suma           = 0.0;
    for( long i = 0; i < numRectangulos; i++ ) {
      x = baseRectangulo * ( ( ( double ) i ) + 0.5 );
      suma += f( x );
    }
    pi = baseRectangulo * suma;
    t2 = System.nanoTime();
    tSec = ( ( double ) ( t2 - t1 ) ) / 1.0e9;
    System.out.println( "Version secuencial. Numero PI: " + pi );
    System.out.println( "Tiempo secuencial (s.):        " + tSec );


    //
    // Calculo del numero PI de forma paralela:
    // Multiples acumulaciones por hebra.
    //
    System.out.println();
    System.out.print( "Inicio del calculo paralelo: " );
    System.out.println( "Multiples acumulaciones por hebra." );
    t1 = System.nanoTime();


    a = new Acumula();
    MiHebraMultAcumulaciones[] vHebrasMultAcumulaciones = new MiHebraMultAcumulaciones[numHebras];

    // 1. Creamos y arrancamos las hebras
    for (int i=0; i<numHebras; i++) {
      vHebrasMultAcumulaciones[i] = new MiHebraMultAcumulaciones(i, numHebras, numRectangulos,a);
      vHebrasMultAcumulaciones[i].start();
    }

    // 2.Esperamos a que TODAS las hebras acaben
    try{
      for(int i=0; i<numHebras; i++) {
        vHebrasMultAcumulaciones[i].join();
      }
    } catch (InterruptedException ex) {
      System.err.println("Error en el join de una hebra");
      ex.printStackTrace();
    }

    // 3. Extreamos el valor total del objeto Acumula
    pi = baseRectangulo * a.dameDato();


    t2 = System.nanoTime();
    tPar = ( ( double ) ( t2 - t1 ) ) / 1.0e9;
    System.out.println( "Calculo del numero PI:   " + pi );
    System.out.println( "Tiempo ejecucion (s.):   " + tPar );
    System.out.println( "Incremento velocidad :   " + (tSec/tPar));


    //
    // Calculo del numero PI de forma paralela:
    // Una acumulacion por hebra.
    //
    System.out.println();
    System.out.print( "Inicio del calculo paralelo: " );
    System.out.println( "Una acumulacion por hebra." );
    t1 = System.nanoTime();


    a = new Acumula();
    MiHebraUnaAcumulacion[] vHebrasUnaAcumulacion = new MiHebraUnaAcumulacion[numHebras];

    // 1. Creamos y arrancamos las hebras
    for (int i=0; i<numHebras; i++) {
      vHebrasUnaAcumulacion[i] = new MiHebraUnaAcumulacion(i, numHebras, numRectangulos,a);
      vHebrasUnaAcumulacion[i].start();
    }

    // 2.Esperamos a que TODAS las hebras acaben
    try{
      for(int i=0; i<numHebras; i++) {
        vHebrasUnaAcumulacion[i].join();
      }
    } catch (InterruptedException ex) {
      System.err.println("Error en el join de una hebra");
      ex.printStackTrace();
    }

    // 3. Extreamos el valor total del objeto Acumula
    pi = baseRectangulo * a.dameDato();


    t2 = System.nanoTime();
    tPar = ( ( double ) ( t2 - t1 ) ) / 1.0e9;
    System.out.println( "Calculo del numero PI:   " + pi );
    System.out.println( "Tiempo ejecucion (s.):   " + tPar );
    System.out.println( "Incremento velocidad :   " + (tSec/tPar));


    //
    // Calculo del numero PI de forma paralela:
    // Multiples acumulaciones por hebra (Atomica)
    //
    System.out.println();
    System.out.print( "Inicio del calculo paralelo: " );
    System.out.println( "Multiples acumulaciones por hebra (At)." );
    t1 = System.nanoTime();


    aAtomic = new DoubleAdder();
    MiHebraMultAcumulacionAtomica[] vHebrasMultAcumulacionAtomica = new MiHebraMultAcumulacionAtomica[numHebras];

    // 1. Creamos y arrancamos las hebras
    for (int i=0; i<numHebras; i++) {
      vHebrasMultAcumulacionAtomica[i] = new MiHebraMultAcumulacionAtomica(i, numHebras, numRectangulos,aAtomic);
      vHebrasMultAcumulacionAtomica[i].start();
    }

    // 2.Esperamos a que TODAS las hebras acaben
    try{
      for(int i=0; i<numHebras; i++) {
        vHebrasMultAcumulacionAtomica[i].join();
      }
    } catch (InterruptedException ex) {
      System.err.println("Error en el join de una hebra");
      ex.printStackTrace();
    }

    // 3. Extraemos el valor total del objeto DoubleAdder
    pi = baseRectangulo * aAtomic.sum();


    t2 = System.nanoTime();
    tPar = ( ( double ) ( t2 - t1 ) ) / 1.0e9;
    System.out.println( "Calculo del numero PI:   " + pi );
    System.out.println( "Tiempo ejecucion (s.):   " + tPar );
    System.out.println( "Incremento velocidad :   " + (tSec/tPar));


    //
    // Calculo del numero PI de forma paralela:
    // Una acumulacion por hebra (Atomica).
    //
    System.out.println();
    System.out.print( "Inicio del calculo paralelo: " );
    System.out.println( "Una acumulacion por hebra (At)." );
    t1 = System.nanoTime();


    aAtomic = new DoubleAdder();
    MiHebraUnaAcumulacionAtomica[] vHebrasUnaAcumulacionAtomica = new MiHebraUnaAcumulacionAtomica[numHebras];

    // 1. Creamos y arrancamos las hebras
    for (int i=0; i<numHebras; i++) {
      vHebrasUnaAcumulacionAtomica[i] = new MiHebraUnaAcumulacionAtomica(i, numHebras, numRectangulos,aAtomic);
      vHebrasUnaAcumulacionAtomica[i].start();
    }

    // 2.Esperamos a que TODAS las hebras acaben
    try{
      for(int i=0; i<numHebras; i++) {
        vHebrasUnaAcumulacionAtomica[i].join();
      }
    } catch (InterruptedException ex) {
      System.err.println("Error en el join de una hebra");
      ex.printStackTrace();
    }

    // 3. Extraemos el valor total del objeto DoubleAdder
    pi = baseRectangulo * aAtomic.sum();


    t2 = System.nanoTime();
    tPar = ( ( double ) ( t2 - t1 ) ) / 1.0e9;
    System.out.println( "Calculo del numero PI:   " + pi );
    System.out.println( "Tiempo ejecucion (s.):   " + tPar );
    System.out.println( "Incremento velocidad :   " + (tSec/tPar));


    System.out.println();
    System.out.println( "Fin de programa." );
  }

  // -------------------------------------------------------------------------
  static double f( double x ) {
    return ( 4.0/( 1.0 + x*x ) );
  }
}


// ===========================================================================
class Acumula {
  // ===========================================================================
  double  suma;

  // -------------------------------------------------------------------------
  Acumula() {
    this.suma = 0.0;
  }

  // -------------------------------------------------------------------------
  synchronized void acumulaDato( double dato ) {
    this.suma += dato;
  }

  // -------------------------------------------------------------------------
  synchronized double dameDato() {
    return this.suma;
  }
}

// ===========================================================================
class MiHebraMultAcumulaciones extends Thread { //Hace muchas llamadas al objeto compartido
  // ===========================================================================
  int      miId, numHebras;
  long     numRectangulos;
  Acumula  a;

  // -------------------------------------------------------------------------
  MiHebraMultAcumulaciones( int miId, int numHebras, long numRectangulos, Acumula a ) {
    this.miId = miId; this.numHebras = numHebras;
    this.numRectangulos = numRectangulos;
    this.a = a;
  }

  // -------------------------------------------------------------------------
  public void run() {
    double baseRectangulo = 1.0 / numRectangulos;
    for (int i = miId; i < numRectangulos; i += numHebras) {
      a.acumulaDato(baseRectangulo * f(baseRectangulo * (i + 0.5)));
    }
  }
}

// ===========================================================================
class MiHebraUnaAcumulacion extends Thread { //Hace una unica llamada al objeto compartido al final
  // ===========================================================================
  int      miId, numHebras;
  long     numRectangulos;
  Acumula  a;

  // -------------------------------------------------------------------------
  MiHebraUnaAcumulacion( int miId, int numHebras, long numRectangulos, Acumula a ) {
    this.miId = miId; this.numHebras = numHebras;
    this.numRectangulos = numRectangulos;
    this.a = a;
  }

  // -------------------------------------------------------------------------
  public void run() {
    double baseRectangulo = 1.0 / numRectangulos;
    double sumaL = 0.0;
    for (int i = miId; i < numRectangulos; i += numHebras) {
      sumaL += f(baseRectangulo * (i + 0.5));
    }

    a.acumulaDato(sumaL);
  }
}

// ===========================================================================
class MiHebraMultAcumulacionAtomica extends Thread {
  // ===========================================================================
  int      miId, numHebras;
  long     numRectangulos;
  DoubleAdder a;

  // -------------------------------------------------------------------------
  MiHebraMultAcumulacionAtomica( int miId, int numHebras, long numRectangulos, DoubleAdder a ) {
    this.miId = miId; this.numHebras = numHebras;
    this.numRectangulos = numRectangulos;
    this.a = a;
  }

  // -------------------------------------------------------------------------
  public void run() {
    double baseRectangulo = 1.0 / numRectangulos;
    for (int i = miId; i < numRectangulos; i += numHebras) {
      a.add(f(baseRectangulo * (i + 0.5)));
    }
  }
}

// ===========================================================================
class MiHebraUnaAcumulacionAtomica extends Thread {
  // ===========================================================================
  int      miId, numHebras;
  long     numRectangulos;
  DoubleAdder  a;

  // -------------------------------------------------------------------------
  MiHebraUnaAcumulacionAtomica( int miId, int numHebras, long numRectangulos, DoubleAdder a ) {
    this.miId = miId; this.numHebras = numHebras;
    this.numRectangulos = numRectangulos;
    this.a = a;
  }

  // -------------------------------------------------------------------------
  public void run() {
    double baseRectangulo = 1.0 / numRectangulos;
    double sumaL = 0.0;
    for (int i = miId; i < numRectangulos; i += numHebras) {
      sumaL += f(baseRectangulo * (i + 0.5));
    }

    a.add(sumaL);
  }
}