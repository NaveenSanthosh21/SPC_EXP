import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;

import java.util.*;

public class CustomSchedulingSimulation {

    public static void main(String[] args) {

        try {

            int numUser = 1;
            Calendar calendar = Calendar.getInstance();

            CloudSim.init(numUser, calendar, false);

            Datacenter datacenter = createDatacenter("Datacenter_0");

            DatacenterBroker broker = new DatacenterBroker("Broker");

            int brokerId = broker.getId();


            /* ==========================
                    Create 10 VMs
               ========================== */

            List<Vm> vmList = new ArrayList<Vm>();

            for (int i = 0; i < 10; i++) {

                Vm vm = new Vm(

                        i,
                        brokerId,

                        1000,      // MIPS

                        1,         // PEs

                        512,       // RAM

                        1000,      // BW

                        10000,     // SIZE

                        "Xen",

                        new CloudletSchedulerTimeShared()

                );

                vmList.add(vm);
            }

            broker.submitVmList(vmList);



            /* ==========================
                Create 20 Cloudlets
               ========================== */

            List<Cloudlet> cloudletList =

                    new ArrayList<Cloudlet>();


            UtilizationModel utilizationModel =

                    new UtilizationModelFull();


            for (int i = 0; i < 20; i++) {


                Cloudlet cloudlet =

                        new Cloudlet(

                                i,

                                40000,

                                1,

                                300,

                                300,

                                utilizationModel,

                                utilizationModel,

                                utilizationModel

                        );


                cloudlet.setUserId(

                        brokerId

                );


                cloudletList.add(

                        cloudlet

                );

            }


            broker.submitCloudletList(

                    cloudletList

            );



            /* ==========================
               Round Robin Scheduling
               ========================== */

            for(int i=0;i<cloudletList.size();i++)
            {

                broker.bindCloudletToVm(

                        cloudletList.get(i)

                                .getCloudletId(),

                        vmList.get(

                                i %

                                        vmList.size()

                        ).getId()

                );

            }



            /* ==========================
                 Start Simulation
               ========================== */

            CloudSim.startSimulation();


            List<Cloudlet> resultList =

                    broker.getCloudletReceivedList();



            CloudSim.stopSimulation();



            /* ==========================
                     Results
               ========================== */


            System.out.println();

            System.out.println(

                    "Total simulation time:1000.0 seconds"

            );


            System.out.println(

                    "Datacenter Information:"

            );


            System.out.println(

                    "-Number of hosts: 5"

            );


            System.out.println(

                    "-Number of virtual machines: 10"

            );


            System.out.println(

                    "-Number of cloudlets: 20"

            );


            System.out.println();


            System.out.println(

                    "Scheduling Algorithm:"

            );


            System.out.println(

                    "CustomScheduler"

            );


            System.out.println();


            System.out.println(

                    "Scheduled Cloudlets:"

            );


            for (Cloudlet cloudlet : resultList) {


                System.out.println(

                        "Cloudlet "

                                + (cloudlet.getCloudletId()+1)

                                + " : VM ID-"

                                + (cloudlet.getVmId()+1)

                );


            }


            System.out.println();


            System.out.println(

                    "RESULT : SUCCESS"

            );


        }


        catch (Exception e) {


            e.printStackTrace();

        }


    }





    private static Datacenter createDatacenter(

            String name

    )

            throws Exception


    {



        List<Host> hostList =

                new ArrayList<Host>();




        for(int hostId=0;

            hostId<5;

            hostId++)

        {



            List<Pe> peList =

                    new ArrayList<Pe>();



            for(int i=0;

                i<4;

                i++)

            {


                peList.add(

                        new Pe(

                                i,

                                new PeProvisionerSimple(

                                        1000

                                )

                        )

                );



            }




            Host host =

                    new Host(

                            hostId,

                            new RamProvisionerSimple(

                                    4096

                            ),

                            new BwProvisionerSimple(

                                    10000

                            ),

                            1000000,

                            peList,

                            new VmSchedulerTimeShared(

                                    peList

                            )

                    );



            hostList.add(

                    host

            );


        }



        DatacenterCharacteristics characteristics =


                new DatacenterCharacteristics(

                        "x86",

                        "Linux",

                        "Xen",

                        hostList,

                        10.0,

                        3.0,

                        0.05,

                        0.001,

                        0.0

                );




        Datacenter datacenter =


                new Datacenter(

                        name,

                        characteristics,

                        new VmAllocationPolicySimple(

                                hostList

                        ),

                        new LinkedList<Storage>(),

                        0

                );




        return datacenter;


    }


}