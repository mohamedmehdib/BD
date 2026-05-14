package Model;

public class CoupException extends Exception{
	public CoupException(String message) {
        super(message);
    }
	public CoupException(Position coup) {
        super();
    }
	
}
