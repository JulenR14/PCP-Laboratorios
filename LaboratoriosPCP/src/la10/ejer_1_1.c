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
  int i, suma, aux, dato;
  MPI_Status st ;
  // Cada proceso dispone de un dato cualquiera.
  dato = numProcs - miId + 1;
  printf( "Proc %d Dato vale: %d \n", miId, dato );
 
  // Suma con comunicaciones punto a punto.
  if( miId == 0 ) {
    // El proceso 0 empieza la suma con su propio dato
    suma = dato;
    // Recibe un mensaje de cada uno de los demas procesos
    for( i = 1; i < numProcs; i++ ) {
      MPI_Recv( &aux, 1, MPI_INT, i, 88, MPI_COMM_WORLD, &st );
      suma += aux;
    }
    printf( "Proc %d Suma vale: %d \n", miId, suma );
  } else {
    // El resto de procesos envia su dato al proceso 0
    MPI_Send( &dato, 1, MPI_INT, 0, 88, MPI_COMM_WORLD );
  }
  
  // --------------------------------------------------------------------------

  // Finalizacion de MPI.
  MPI_Finalize();

  // Fin de programa.
  printf( "Final de programa (%d) \n", miId );
  return 0;
}
