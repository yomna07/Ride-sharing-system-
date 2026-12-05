
public class SharedRide extends Ride implements ISharedRide{
	
	private final IBST<Integer , IRider> riders; // several riders
	
	
	public SharedRide (int id , String pickL  , String dropL  , ITimeSlot time , IDriver d) {
		super (id , pickL , dropL , time , d  );
		riders = new BST <Integer , IRider>();
		
	}

	
	public boolean addParticipant(IRider rider) { //adds rider

		return riders.insert( rider.getId() , rider);
	}

	
	public boolean removeParticipantById(int riderId) {  
		
		return riders.removeKey(riderId); 
		}
			

	public boolean isEmpty() {
		return riders.empty();
	}


	public boolean hasRider(int riderId) { //looks through the participants of the ride searching for a specific rider by id
	
		return riders.findKey(riderId);
		}
			
	
	
	ppublic String toString() {
    LinkedList<IRider> riderList = riders.inOrder();

    String print = "[Shared Ride] "
        + super.toString() + ", Riders: ";

    if (riders.empty())
        return print + "No riders yet";

    riderList.findFirst();

    while (!riderList.last()) {
        print = print + riderList.retrieve().toString() + "; ";
        riderList.findNext();
    }

    print = print + riderList.retrieve().toString();

    return print;
}
	

	public LinkedList<IRider> getParticipants() {
		return riders.inOrder();
	}

}
