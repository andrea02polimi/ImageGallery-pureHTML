package it.polimi.tiw.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CellDAO {
	
	private Connection connection;
	
	public CellDAO(Connection connection) {
		this.connection = connection;
	}

	public int alignPositions(int deletedPosition, int albumId) throws SQLException {
		String query = "UPDATE Cell SET position = position - 1 where position > ? AND idAlbum = ?";
        int code = 0;
        PreparedStatement pstatement = null;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setInt(1, deletedPosition);
            pstatement.setInt(2, albumId);
            code = pstatement.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            try {
                if (pstatement != null) {
                    pstatement.close();
                }
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        }
        return code;
	}
		
	public int getPosition(int idImage, int idAlbum) throws SQLException {
		String query = "SELECT position FROM Cell WHERE IdImage = ? AND idAlbum = ?";
		ResultSet result = null;
        PreparedStatement pstatement = null;
        int position = 0;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setInt(1, idImage);
            pstatement.setInt(2, idAlbum);
            result = pstatement.executeQuery();
            if (result.next()) {
                position = result.getInt(1);
            } 
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            try {
                if (result != null) {
                    result.close();
                }
            } catch (Exception e1) {
                throw new SQLException(e1);
            }
            try {
                if (pstatement != null) {
                    pstatement.close();
                }
            } catch (Exception e2) {
                throw new SQLException(e2);
            }
        }
        return position;
	}
	
	public List<Integer> getIdImagesByAlbum(int idAlbum) throws SQLException {
		String query = "SELECT idImage FROM Cell WHERE idAlbum = ?";
		ResultSet result = null;
		PreparedStatement pstatement = null;
		List<Integer> sol = new ArrayList<>();
		try {
			pstatement = connection.prepareStatement(query);
			pstatement.setInt(1, idAlbum);
			result = pstatement.executeQuery();
			while(result.next()) {
				sol.add(result.getInt("idImage"));
			}
		}catch (SQLException e){
			throw e;
		}finally {
			try {
				if(result != null) {
					result.close();
				}
			}catch (Exception e1) {
				throw e1;
			}
			try {
				if(pstatement != null) {
					pstatement.close();
				}
			}catch (Exception e2) {
				throw e2;
			}
		}	
		return sol;
	}
	
	public List<Integer> getIdAlbumsByImage(int idImage) throws SQLException {
		String query = "SELECT idAlbum FROM Cell WHERE idImage = ?";
		ResultSet result = null;
		PreparedStatement pstatement = null;
		List<Integer> sol = new ArrayList<>();
		try {
			pstatement = connection.prepareStatement(query);
			pstatement.setInt(1, idImage);
			result = pstatement.executeQuery();
			while(result.next()) {
				sol.add(result.getInt("idAlbum"));
			}
		}catch (SQLException e){
			throw e;
		}finally {
			try {
				if(result != null) {
					result.close();
				}
			}catch (Exception e1) {
				throw e1;
			}
			try {
				if(pstatement != null) {
					pstatement.close();
				}
			}catch (Exception e2) {
				throw e2;
			}
		}	
		return sol;
	}
	
	public String getAlbumSize(int idAlbum) throws SQLException {
		String query = "SELECT count(*) AS num FROM Cell WHERE idAlbum = ?";
		String sol = null;
		ResultSet result = null;
        PreparedStatement pstatement = null;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setInt(1, idAlbum);
            result = pstatement.executeQuery();
            if (result.next()) {
                sol = result.getString("num"); 
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            try {
                if (result != null) {
                    result.close();
                }
            } catch (Exception e1) {
                throw new SQLException(e1);
            }
            try {
                if (pstatement != null) {
                    pstatement.close();
                }
            } catch (Exception e2) {
                throw new SQLException(e2);
            }
        }
		return sol;
	}

    public int getLastPosition(int idAlbum) throws SQLException {
        String query = "SELECT MAX(position) AS max_position FROM Cell WHERE idAlbum = ?";
        PreparedStatement pstatement = null;
        ResultSet resultSet = null;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setInt(1, idAlbum);
            resultSet = pstatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("max_position");
            } else {
                throw new SQLException("No records found for idAlbum: " + idAlbum);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new SQLException(e);
        } finally {
            if (resultSet != null) {
                try {
                    resultSet.close();
                } catch (Exception e1) {
                    e1.printStackTrace();
                }
            }
            if (pstatement != null) {
                try {
                    pstatement.close();
                } catch (Exception e1) {
                    e1.printStackTrace();
                }
            }
        }
    }

    public void addImageInAlbum(int idAlbum, int idImage, int position) throws SQLException{
        connection.setAutoCommit(false);

        String query1 = "INSERT into Cell (idAlbum, idImage, position) VALUES(?, ?, ?)";

        PreparedStatement pstatement1 = null;
        try {
            pstatement1 = connection.prepareStatement(query1);
            pstatement1.setInt(1, idAlbum);
            pstatement1.setInt(2, idImage);
            pstatement1.setInt(3, position);
            pstatement1.executeUpdate();

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw new SQLException(e);
        } finally {
            connection.setAutoCommit(true);
            if (pstatement1 != null) {
                try {
                    pstatement1.close();
                } catch (Exception e) {
                    throw e;
                }
            }
        }
    }
}
