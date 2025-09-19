package fajitasmaster.fr;

import java.util.ArrayList;

public class Launcher{

	private static int maxNbProcess = 3;

	public static void main(String[] args) throws InterruptedException{
		EventBusService.getInstance();

		ArrayList<Process> processes = new ArrayList<Process>();

		for(int i=0; i<maxNbProcess; i++) {
			Process p = new Process("P"+i);
			processes.add(p);
		}

		try{
			Thread.sleep(2500);
		}catch(Exception e){
			e.printStackTrace();
		}

		for(int i=0; i<maxNbProcess; i++) {
			processes.get(i).stop();
		}
	}
}
