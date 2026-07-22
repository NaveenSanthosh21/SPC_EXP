import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;
import java.util.*;

public class ResourceManagementSimulation {

    public static void main(String[] args) {
        int numUsers = 1;
        Calendar calendar = Calendar.getInstance();
        CloudSim.init(numUsers, calendar, false);

        Datacenter datacenter = createDatacenter("Datacenter");
        DatacenterBroker broker = createBroker();
        
        if (broker == null) {
            System.err.println("Broker creation failed.");
            return;
        }

        int brokerId = broker.getId();

        int numVMs = 10;
        int numCloudlets = 20;

        List<Vm> vmList = createVMs(numVMs, brokerId);
        List<Cloudlet> cloudletList = createCloudlets(numCloudlets, brokerId, vmList);

        broker.submitVmList(vmList);
        broker.submitCloudletList(cloudletList);

        CloudSim.startSimulation();
        CloudSim.stopSimulation();

        List<Cloudlet> finishedCloudlets = broker.getCloudletReceivedList();
        printResults(finishedCloudlets);
    }

    private static Datacenter createDatacenter(String name) {
        List<Host> hostList = new ArrayList<>();
        
        for (int i = 0; i < 5; i++) {
            List<Pe> peList = new ArrayList<>();
            peList.add(new Pe(0, new PeProvisionerSimple(1000)));

            int ram = 4096;
            long storage = 1000000;
            int bw = 10000;

            hostList.add(new Host(
                i,
                new RamProvisionerSimple(ram),
                new BwProvisionerSimple(bw),
                storage,
                peList,
                new VmSchedulerTimeShared(peList)
            ));
        }

        String arch = "x86";
        String os = "Linux";
        String vmm = "Xen";
        double time_zone = 10.0;
        double cost = 3.0;
        double costPerMem = 0.05;
        double costPerStorage = 0.001;
        double costPerBw = 0.0;

        DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
            arch, os, vmm, hostList, time_zone, cost, costPerMem, costPerStorage, costPerBw
        );

        Datacenter datacenter = null;
        try {
            datacenter = new Datacenter(name, characteristics, new VmAllocationPolicySimple(hostList), new LinkedList<>(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return datacenter;
    }

    private static DatacenterBroker createBroker() {
        DatacenterBroker broker = null;
        try {
            broker = new DatacenterBroker("Broker");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return broker;
    }

    private static List<Vm> createVMs(int numVMs, int brokerId) {
        List<Vm> vmList = new ArrayList<>();
        for (int i = 0; i < numVMs; i++) {
            int mips = 1000;
            int ram = 512;
            long size = 10000;
            int bw = 1000;
            int pesNumber = 1;

            Vm vm = new Vm(i, brokerId, mips, pesNumber, ram, bw, size, "Xen", new CloudletSchedulerTimeShared());
            vmList.add(vm);
        }
        return vmList;
    }

    private static List<Cloudlet> createCloudlets(int numCloudlets, int brokerId, List<Vm> vmList) {
        List<Cloudlet> cloudletList = new ArrayList<>();
        for (int i = 0; i < numCloudlets; i++) {
            long length = 40000;
            int pesNumber = 1;
            long fileSize = 300;
            long outputSize = 300;
            UtilizationModel utilizationModel = new UtilizationModelFull();

            Cloudlet cloudlet = new Cloudlet(i, length, pesNumber, fileSize, outputSize, utilizationModel, utilizationModel, utilizationModel);
            cloudlet.setUserId(brokerId);
            cloudlet.setVmId(vmList.get(i % vmList.size()).getId());
            cloudletList.add(cloudlet);
        }
        return cloudletList;
    }

    private static void printResults(List<Cloudlet> cloudlets) {
        System.out.println("--- Simulation Results ---");
        for (Cloudlet cloudlet : cloudlets) {
            System.out.println("Cloudlet ID: " + cloudlet.getCloudletId() +
                               ", VM ID: " + cloudlet.getVmId() +
                               ", Status: " + (cloudlet.getCloudletStatus() == Cloudlet.SUCCESS ? "Success" : "Failed") +
                               ", Execution Time: " + cloudlet.getActualCPUTime() +
                               ", Finish Time: " + cloudlet.getFinishTime());
        }
    }
}