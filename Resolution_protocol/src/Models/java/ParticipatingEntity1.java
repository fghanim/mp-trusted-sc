/* Do not remove or modify this comment!  It is required for file identification!
DNL
platform:/resource/Resolution_protocol/src/Models/dnl/ParticipatingEntity1.dnl
-552432951
 Do not remove or modify this comment!  It is required for file identification! */
package Models.java;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import java.io.File;
import java.io.Serializable;

import java.net.URI;
import java.net.URISyntaxException;

import java.util.ArrayList;

import com.ms4systems.devs.core.message.Message;
import com.ms4systems.devs.core.message.MessageBag;
import com.ms4systems.devs.core.message.Port;
import com.ms4systems.devs.core.message.impl.MessageBagImpl;
import com.ms4systems.devs.core.model.impl.AtomicModelImpl;
import com.ms4systems.devs.core.simulation.Simulation;
import com.ms4systems.devs.core.simulation.Simulator;
import com.ms4systems.devs.core.simulation.impl.SimulationImpl;
import com.ms4systems.devs.extensions.PhaseBased;
import com.ms4systems.devs.extensions.StateVariableBased;
import com.ms4systems.devs.helpers.impl.SimulationOptionsImpl;
import com.ms4systems.devs.simviewer.standalone.SimViewer;

@SuppressWarnings("unused")
public class ParticipatingEntity1 extends AtomicModelImpl implements PhaseBased,
    StateVariableBased {
    private static final long serialVersionUID = 1L;

    // Declare state variables
    private PropertyChangeSupport propertyChangeSupport =
        new PropertyChangeSupport(this);
    String phase = "waitforResolveIssue1";
    String previousPhase = null;
    Double sigma = Double.POSITIVE_INFINITY;
    Double previousSigma = Double.NaN;

    // End state variables

    // Input ports
    //ID:INP:0
    public final Port<Serializable> inResolveIssue2 =
        addInputPort("inResolveIssue2", Serializable.class);

    //ENDID
    //ID:INP:1
    public final Port<Serializable> inResolveIssue1 =
        addInputPort("inResolveIssue1", Serializable.class);

    //ENDID
    //ID:INP:2
    public final Port<Serializable> inOkay =
        addInputPort("inOkay", Serializable.class);

    //ENDID
    // End input ports

    // Output ports
    //ID:OUTP:0
    public final Port<Serializable> outIssueNotResolved =
        addOutputPort("outIssueNotResolved", Serializable.class);

    //ENDID
    //ID:OUTP:1
    public final Port<Serializable> outIssueResolved =
        addOutputPort("outIssueResolved", Serializable.class);

    //ENDID
    //ID:OUTP:2
    public final Port<Serializable> outRespond =
        addOutputPort("outRespond", Serializable.class);

    //ENDID
    // End output ports
    protected SimulationOptionsImpl options = new SimulationOptionsImpl();
    protected double currentTime;

    // This variable is just here so we can use @SuppressWarnings("unused")
    private final int unusedIntVariableForWarnings = 0;

    public ParticipatingEntity1() {
        this("ParticipatingEntity1");
    }

    public ParticipatingEntity1(String name) {
        this(name, null);
    }

    public ParticipatingEntity1(String name, Simulator simulator) {
        super(name, simulator);
    }

    public void initialize() {
        super.initialize();

        currentTime = 0;

        passivateIn("waitforResolveIssue1");

    }

    @Override
    public void internalTransition() {
        currentTime += sigma;

        if (phaseIs("sendIssueResolved")) {
            getSimulator()
                .modelMessage("Internal transition from sendIssueResolved");

            //ID:TRA:sendIssueResolved
            passivateIn("waitforResolveIssue2");

            //ENDID
            // Internal event code
            //ID:INT:sendIssueResolved
            //place your own code for internal event here.

            //ENDID
            // End internal event code
            return;
        }
        if (phaseIs("sendRespond")) {
            getSimulator().modelMessage("Internal transition from sendRespond");

            //ID:TRA:sendRespond
            holdIn("sendIssueNotResolved", 1.0);

            //ENDID
            // Internal event code
            //ID:INT:sendRespond
            //place your own code for internal event here.

            //ENDID
            // End internal event code
            return;
        }
        if (phaseIs("sendIssueNotResolved")) {
            getSimulator()
                .modelMessage("Internal transition from sendIssueNotResolved");

            //ID:TRA:sendIssueNotResolved
            passivateIn("passive");

            //ENDID
            // Internal event code
            //ID:INT:sendIssueNotResolved
            //place your own code for internal event here.

            //ENDID
            // End internal event code
            return;
        }

        //passivate();
    }

    @Override
    public void externalTransition(double timeElapsed, MessageBag input) {
        currentTime += timeElapsed;
        // Subtract time remaining until next internal transition (no effect if sigma == Infinity)
        sigma -= timeElapsed;

        // Store prior data
        previousPhase = phase;
        previousSigma = sigma;

        // Fire state transition functions
        if (phaseIs("waitforResolveIssue1")) {
            if (input.hasMessages(inResolveIssue1)) {
                ArrayList<Message<Serializable>> messageList =
                    inResolveIssue1.getMessages(input);

                passivateIn("waitforOkay");

                // Fire state and port specific external transition functions
                //ID:EXT:waitforResolveIssue1:inResolveIssue1
                //Add your own code
                Serializable variable = messageList.get(0).getData();

                //ENDID
                // End external event code
                return;
            }
        }

        if (phaseIs("waitforOkay")) {
            if (input.hasMessages(inOkay)) {
                ArrayList<Message<Serializable>> messageList =
                    inOkay.getMessages(input);

                holdIn("sendIssueResolved", 1.0);

                // Fire state and port specific external transition functions
                //ID:EXT:waitforOkay:inOkay
                //Add your own code
                Serializable variable = messageList.get(0).getData();

                //ENDID
                // End external event code
                return;
            }
        }

        if (phaseIs("waitforResolveIssue2")) {
            if (input.hasMessages(inResolveIssue2)) {
                ArrayList<Message<Serializable>> messageList =
                    inResolveIssue2.getMessages(input);

                holdIn("sendRespond", 1.0);

                // Fire state and port specific external transition functions
                //ID:EXT:waitforResolveIssue2:inResolveIssue2
                //Add your own code
                Serializable variable = messageList.get(0).getData();

                //ENDID
                // End external event code
                return;
            }
        }
    }

    @Override
    public void confluentTransition(MessageBag input) {
        // confluentTransition with internalTransition first (by default)
        internalTransition();
        externalTransition(0, input);
    }

    @Override
    public Double getTimeAdvance() {
        return sigma;
    }

    @Override
    public MessageBag getOutput() {
        MessageBag output = new MessageBagImpl();

        if (phaseIs("sendIssueResolved")) {
            // Output event code
            //ID:OUT:sendIssueResolved
            //Add your own code
            output.add(outIssueResolved, null);

            //ENDID
            // End output event code
        }
        if (phaseIs("sendRespond")) {
            // Output event code
            //ID:OUT:sendRespond
            //Add your own code
            output.add(outRespond, null);

            //ENDID
            // End output event code
        }
        if (phaseIs("sendIssueNotResolved")) {
            // Output event code
            //ID:OUT:sendIssueNotResolved
            //Add your own code
            output.add(outIssueNotResolved, null);

            //ENDID
            // End output event code
        }
        return output;
    }

    // Custom function definitions

    // End custom function definitions
    public static void main(String[] args) {
        SimulationOptionsImpl options = new SimulationOptionsImpl(args, true);

        // Uncomment the following line to disable SimViewer for this model
        // options.setDisableViewer(true);

        // Uncomment the following line to disable plotting for this model
        // options.setDisablePlotting(true);

        // Uncomment the following line to disable logging for this model
        // options.setDisableLogging(true);
        ParticipatingEntity1 model = new ParticipatingEntity1();
        model.options = options;

        if (options.isDisableViewer()) { // Command line output only
            Simulation sim =
                new SimulationImpl("ParticipatingEntity1 Simulation", model,
                    options);
            sim.startSimulation(0);
            sim.simulateIterations(Long.MAX_VALUE);
        } else { // Use SimViewer
            SimViewer viewer = new SimViewer();
            viewer.open(model, options);
        }
    }

    public void addPropertyChangeListener(String propertyName,
        PropertyChangeListener listener) {
        propertyChangeSupport.addPropertyChangeListener(propertyName, listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        propertyChangeSupport.removePropertyChangeListener(listener);
    }

    // State variables
    public String[] getStateVariableNames() {
        return new String[] {  };
    }

    public Object[] getStateVariableValues() {
        return new Object[] {  };
    }

    public Class<?>[] getStateVariableTypes() {
        return new Class<?>[] {  };
    }

    public void setStateVariableValue(int index, Object value) {
        switch (index) {

            default:
                return;
        }
    }

    // Convenience functions
    protected void passivate() {
        passivateIn("passive");
    }

    protected void passivateIn(String phase) {
        holdIn(phase, Double.POSITIVE_INFINITY);
    }

    protected void holdIn(String phase, Double sigma) {
        this.phase = phase;
        this.sigma = sigma;
        getSimulator()
            .modelMessage("Holding in phase " + phase + " for time " + sigma);
    }

    protected static File getModelsDirectory() {
        URI dirUri;
        File dir;
        try {
            dirUri = ParticipatingEntity1.class.getResource(".").toURI();
            dir = new File(dirUri);
        } catch (URISyntaxException e) {
            e.printStackTrace();
            throw new RuntimeException(
                "Could not find Models directory. Invalid model URL: " +
                ParticipatingEntity1.class.getResource(".").toString());
        }
        boolean foundModels = false;
        while (dir != null && dir.getParentFile() != null) {
            if (dir.getName().equalsIgnoreCase("java") &&
                  dir.getParentFile().getName().equalsIgnoreCase("models")) {
                return dir.getParentFile();
            }
            dir = dir.getParentFile();
        }
        throw new RuntimeException(
            "Could not find Models directory from model path: " +
            dirUri.toASCIIString());
    }

    protected static File getDataFile(String fileName) {
        return getDataFile(fileName, "txt");
    }

    protected static File getDataFile(String fileName, String directoryName) {
        File modelDir = getModelsDirectory();
        File dir = new File(modelDir, directoryName);
        if (dir == null) {
            throw new RuntimeException("Could not find '" + directoryName +
                "' directory from model path: " + modelDir.getAbsolutePath());
        }
        File dataFile = new File(dir, fileName);
        if (dataFile == null) {
            throw new RuntimeException("Could not find '" + fileName +
                "' file in directory: " + dir.getAbsolutePath());
        }
        return dataFile;
    }

    protected void msg(String msg) {
        getSimulator().modelMessage(msg);
    }

    // Phase display
    public boolean phaseIs(String phase) {
        return this.phase.equals(phase);
    }

    public String getPhase() {
        return phase;
    }

    public String[] getPhaseNames() {
        return new String[] {
            "waitforResolveIssue1", "waitforOkay", "sendIssueResolved",
            "waitforResolveIssue2", "sendRespond", "sendIssueNotResolved",
            "passive"
        };
    }
}
