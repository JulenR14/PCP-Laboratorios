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
  int suma, aux, dato;
  MPI_Status st ;
  // Cada proceso dispone de un dato cualquiera
  dato = numProcs - miId + 1;
  printf( "Proc %d Dato vale: %d \n", miId, dato );
 
  // Suma de los pares en CADENA: el mayor par empieza y la suma parcial
  // va bajando de par en par hasta llegar al 0
  if( miId % 2 == 0 ) {
    suma = dato;
    // Si existe un par por encima de mi, recibo su suma parcial
    if( miId + 2 < numProcs ) {
      MPI_Recv( &aux, 1, MPI_INT, miId + 2, 88, MPI_COMM_WORLD, &st );
      suma += aux;
    }
    if( miId != 0 ) {
      // Paso mi suma parcial al par inferior
      MPI_Send( &suma, 1, MPI_INT, miId - 2, 88, MPI_COMM_WORLD );
    } else {
      // El proceso 0 no envia: tiene la suma final
      printf( "Proc %d Suma vale: %d \n", miId, suma );
    }
  }
  // Los procesos impares no participan
  
  // --------------------------------------------------------------------------

  // Finalizacion de MPI.
  MPI_Finalize();

  // Fin de programa.
  printf( "Final de programa (%d) \n", miId );
  return 0;
}
