
public abstract class Ride implements IRide{

	protected final  String pickUpLocation;
	protected final String dropOffLocation;
	protected final ITimeSlot timeSlot;
	protected final IDriver driver;
	protected final int RideID;
	
	public Ride (int RideID, String pickUpLocation ,  String dropOffLocation , ITimeSlot timeSlot , IDriver driver ) {
		this.pickUpLocation = pickUpLocation;
		this.dropOffLocation = dropOffLocation;
		this.timeSlot = timeSlot; 
		this.driver = driver;
		this.RideID = RideID;
		
	}
	
	public String getPickupLocation() {
		return pickUpLocation;
		}
	

	public String getDropoffLocation() {
		return dropOffLocation;
		}
	
	public ITimeSlot getTimeSlot() {
		return timeSlot;
		}

	public int getRideId() {
		return RideID;
	}

	public IDriver getDriver() {
		return driver;
		}


	public abstract boolean hasRider(int riderId);

	public String toString() {
		return "Ride ID: " + RideID + "\nPickup Location: " + pickUpLocation + "\nPick up time: " + timeSlot.getStart().format() +  "\nDropoff Location: " + dropOffLocation + "\nDrop off time: " + timeSlot.getEnd().format()  +"\nRide Driver: " + driver.getName() + "\nDriver ID: " + driver.getId() + "\n" ;
	}

	
	public int compareTo(IRide other) { //comparing rides by ride ID
		
		if (RideID == other.getRideId())
			return 0;
		return RideID > other.getRideId()? 1: -1;
		
	}
		
		
	}
