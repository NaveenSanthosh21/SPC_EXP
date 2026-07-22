import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import java.util.*;

public class CloudSimResourceRunner {

    public static void main(String[] args) {
        int numUsers = 1;
        Calendar calendar = Calendar.getInstance();
        CloudSim.init(numUsers, calendar, false);

        Datacenter datacenter = createDatacenter("Datacenter_1");
        DatacenterBroker broker = createBroker();
        
        if (broker == null || datacenter == null) {
            System.err.println("Failed to initialize broker or datacenter.");
            return;
        }

        int numVMs = 10;
        int numCloudlets = 20;

        List<Vm> vmList = createVMs(numVMs, broker.getId());
        List<Cloudlet> cloudletList = createCloudlets(numCloudlets, broker.getId());

        broker.submitVmList(vmList);
        broker.submitCloudletList(cloudletList);

        CloudSim.startSimulation();
        CloudSim.stopSimulation();

        List<Cloudlet> finishedCloudlets = broker.getCloudletReceivedList();
        printResults(finishedCloudlets);
    }

    private static Datacenter createDatacenter(String name) {
        List<Host> hostList = new ArrayList<>();
        
        for (int i = 0; i < 2; i++) {
            int mips = 2000;
            int ram = 4096;
            long storage = 1000000;
            int bw = 10000;

            List<Pe> peList = new ArrayList<>();
            peList.add(new Pe(0, new PeProvisionerSimple(mips)));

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
            datacenter = new Datacenter(name, characteristics, new VmAllocationPolicySimple(hostList), new ArrayList<>(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return datacenter;
    }

    private static DatacenterBroker createBroker() {
        DatacenterBroker broker = null;
        try {
            broker = new DatacenterBroker("Broker_1");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return broker;
    }

    private static List<Vm> createVMs(int numVMs, int brokerId) {
        List<Vm> list = new ArrayList<>();
        for (int i = 0; i < numVMs; i++) {
            int mips = 1000;
            int ram = 512;
            long size = 10000;
            int bw = 1000;
            int pesNumber = 1;

            Vm vm = new Vm(i, brokerId, mips, pesNumber, ram, bw, size, "Xen", new CloudletSchedulerTimeShared());
            list.add(vm);
        }
        return list;
    }

    private static List<Cloudlet> createCloudlets(int numCloudlets, int brokerId) {
        List<Cloudlet> list = new ArrayList<>();
        UtilizationModel utilizationModel = new UtilizationModelFull();

        for (int i = 0; i < numCloudlets; i++) {
            long length = 40000;
            int pesNumber = 1;
            long fileSize = 300;
            long outputSize = 300;

            Cloudlet cloudlet = new Cloudlet(i, length, pesNumber, fileSize, outputSize, utilizationModel, utilizationModel, utilizationModel);
            cloudlet.setUserId(brokerId);
            list.add(cloudlet);
        }
        return list;
    }

    private static void printResults(List<Cloudlet> cloudlets) {
        System.out.println("\n========== SIMULATION EXECUTION RESULTS ==========");
        for (Cloudlet cloudlet : cloudlets) {
            System.out.printf("Cloudlet ID: %-3d | VM ID: %-3d | Status: %-10s | Start: %-6.2f | Finish: %-6.2f%n",
                               cloudlet.getCloudletId(), 
                               cloudlet.getVmId(), 
                               cloudlet.getCloudletStatusString(), 
                               cloudlet.getExecStartTime(), 
                               cloudlet.getFinishTime());
        }
        System.out.println("==================================================");
    }
}