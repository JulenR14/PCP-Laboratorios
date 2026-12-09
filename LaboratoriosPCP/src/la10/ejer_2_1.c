#include <stdio.h>
#include <stdlib.h>
#include <mpi.h>

// ============================================================================
int main( int argc, char * argv[] ) {
  int  numProcs, miId;

  // Inicializa MPI.
  MPI_Init( &argc, &argv );
  MPI_Comm_size( MPI_COMM_WORLD, &numProcs );
  MPI_Comm_rank( MPI_COMM_WORLD, &miId );
  
  // --------------------------------------------------------------------------
  int prc, suma, aux, dato;
  MPI_Status st ;
  // Cada proceso dispone de un dato cualquiera.
  dato = numProcs - miId + 1;
  printf( "Proc %d Dato vale: %d \n", miId, dato );
 
  // Suma de los datos de los procesos PARES con comunicaciones punto a punto.
  // Solo participan en la comunicacion los procesos pares.
  if( miId == 0 ) {
    // El proceso 0 (que es par) empieza con su propio dato
    suma = dato;
    // y recibe solo de los procesos pares: 2, 4, 6, ...
    for( prc = 2; prc < numProcs; prc += 2 ) {
      MPI_Recv( &aux, 1, MPI_INT, prc, 88, MPI_COMM_WORLD, &st );
      suma += aux;
    }
    printf( "Proc %d Suma vale: %d \n", miId, suma );
  } else if( miId % 2 == 0 ) {
    // Los procesos pares (distintos de 0) envian su dato al proceso 0.
    MPI_Send( &dato, 1, MPI_INT, 0, 88, MPI_COMM_WORLD );
  }
  // Los procesos impares no hacen nada.
  
  // --------------------------------------------------------------------------

  // Finalizacion de MPI.
  MPI_Finalize();

  // Fin de programa.
  printf( "Final de programa (%d) \n", miId );
  return 0;
}
