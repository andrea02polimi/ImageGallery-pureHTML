package it.polimi.tiw.dao;

public class CellDAO {
	
	//questi metodi sono per la tabella Cell
	public int addImageIntoAlbum(int idImage, int idAlbum, int position) {return 0;}
		
	//UPDATE Cell SET position = position - 1 WHERE position > ?
	//e ? ci passo come parametro l'indice della posizione eliminata 
	public int alignPositions(int deletedPosition) {return 0;}
		
	public int getPosition(int idImage, int idAlbum) {return 0;}

}
