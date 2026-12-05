public class PrivateRide extends Ride implements IPrivateRide{
	
	private final IRider rider; // one rider only
	
	public PrivateRide (int id, String pickupL , String dropoffL , ITimeSlot time, IRider rider ,IDriver d ) {
		super (id , pickupL ,  dropoffL , time , d );
		this.rider = rider;
	}


	public IRider getRider() {
		return rider;
	}


	
	public boolean hasRider(int riderId) {
		
		return rider != null && rider.getId() == riderId ;
	}
	
	public String toString() {
		return "[Private Ride]\n" + super.toString() + "Rider: " + rider.getName() +"\nRider ID: "+ rider.getId() +"\n";
	}

}
