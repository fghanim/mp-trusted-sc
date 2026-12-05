/* Do not remove or modify this comment!  It is required for file identification!
DNL
platform:/resource/Resolution_protocol/src/Models/dnl/ResolutionSC.dnl
-414680466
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
public class ResolutionSC extends AtomicModelImpl implements PhaseBased,
    StateVariableBased {
    private static final long serialVersionUID = 1L;

    // Declare state variables
    private PropertyChangeSupport propertyChangeSupport =
        new PropertyChangeSupport(this);
    String phase = "sendResolveIssue1";
    String previousPhase = null;
    Double sigma = 1.0;
    Double previousSigma = Double.NaN;

    // End state variables

    // Input ports
    //ID:INP:0
    public final Port<Serializable> inIssueNotResolved =
        addInputPort("inIssueNotResolved", Serializable.class);

    //ENDID
    //ID:INP:1
    public final Port<Serializable> inIssueResolved =
        addInputPort("inIssueResolved", Serializable.class);

    //ENDID
    //ID:INP:2
    public final Port<Serializable> inStart_Exc =
        addInputPort("inStart_Exc", Serializable.class);

    //ENDID
    // End input ports

    // Output ports
    //ID:OUTP:0
    public final Port<Serializable> outFailed =
        addOutputPort("outFailed", Serializable.class);

    //ENDID
    //ID:OUTP:1
    public final Port<Serializable> outResolveIssue1 =
        addOutputPort("outResolveIssue1", Serializable.class);

    //ENDID
    //ID:OUTP:2
    public final Port<Serializable> outComplete =
        addOutputPort("outComplete", Serializable.class);

    //ENDID
    //ID:OUTP:3
    public final Port<Serializable> outResolveIssue2 =
        addOutputPort("outResolveIssue2", Serializable.class);

    //ENDID
    // End output ports
    protected SimulationOptionsImpl options = new SimulationOptionsImpl();
    protected double currentTime;

    // This variable is just here so we can use @SuppressWarnings("unused")
    private final int unusedIntVariableForWarnings = 0;

    public ResolutionSC() {
        this("ResolutionSC");
    }

    public ResolutionSC(String name) {
        this(name, null);
    }

    public ResolutionSC(String name, Simulator simulator) {
        super(name, simulator);
    }

    public void initialize() {
        super.initialize();

        currentTime = 0;

        holdIn("sendResolveIssue1", 1.0);

    }

    @Override
    public void internalTransition() {
        currentTime += sigma;

        if (phaseIs("sendResolveIssue1")) {
            getSimulator()
                .modelMessage("Internal transition from sendResolveIssue1");

            //ID:TRA:sendResolveIssue1
            passivateIn("waitforIssueResolved");

            //ENDID
            // Internal event code
            //ID:INT:sendResolveIssue1
            //place your own code for internal event here.

            //ENDID
            // End internal event code
            return;
        }
        if (phaseIs("sendComplete")) {
            getSimulator().modelMessage("Internal transition from sendComplete");

            //ID:TRA:sendComplete
            passivateIn("waitforStart_Exc");

            //ENDID
            // Internal event code
            //ID:INT:sendComplete
            //place your own code for internal event here.

            //ENDID
            // End internal event code
            return;
        }
        if (phaseIs("sendResolveIssue2")) {
            getSimulator()
                .modelMessage("Internal transition from sendResolveIssue2");

            //ID:TRA:sendResolveIssue2
            passivateIn("waitforIssueNotResolved");

            //ENDID
            // Internal event code
            //ID:INT:sendResolveIssue2
            //place your own code for internal event here.

            //ENDID
            // End internal event code
            return;
        }
        if (phaseIs("sendFailed")) {
            getSimulator().modelMessage("Internal transition from sendFailed");

            //ID:TRA:sendFailed
            passivateIn("passive");

            //ENDID
            // Internal event code
            //ID:INT:sendFailed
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
        if (phaseIs("waitforIssueResolved")) {
            if (input.hasMessages(inIssueResolved)) {
                ArrayList<Message<Serializable>> messageList =
                    inIssueResolved.getMessages(input);

                holdIn("sendComplete", 1.0);

                // Fire state and port specific external transition functions
                //ID:EXT:waitforIssueResolved:inIssueResolved
                //Add your own code
                Serializable variable = messageList.get(0).getData();

                //ENDID
                // End external event code
                return;
            }
        }

        if (phaseIs("waitforStart_Exc")) {
            if (input.hasMessages(inStart_Exc)) {
                ArrayList<Message<Serializable>> messageList =
                    inStart_Exc.getMessages(input);

                holdIn("sendResolveIssue2", 1.0);

                // Fire state and port specific external transition functions
                //ID:EXT:waitforStart_Exc:inStart_Exc
                //Add your own code
                Serializable variable = messageList.get(0).getData();

                //ENDID
                // End external event code
                return;
            }
        }

        if (phaseIs("waitforIssueNotResolved")) {
            if (input.hasMessages(inIssueNotResolved)) {
                ArrayList<Message<Serializable>> messageList =
                    inIssueNotResolved.getMessages(input);

                holdIn("sendFailed", 1.0);

                // Fire state and port specific external transition functions
                //ID:EXT:waitforIssueNotResolved:inIssueNotResolved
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

        if (phaseIs("sendResolveIssue1")) {
            // Output event code
            //ID:OUT:sendResolveIssue1
            //Add your own code
            output.add(outResolveIssue1, null);

            //ENDID
            // End output event code
        }
        if (phaseIs("sendComplete")) {
            // Output event code
            //ID:OUT:sendComplete
            //Add your own code
            output.add(outComplete, null);

            //ENDID
            // End output event code
        }
        if (phaseIs("sendResolveIssue2")) {
            // Output event code
            //ID:OUT:sendResolveIssue2
            //Add your own code
            output.add(outResolveIssue2, null);

            //ENDID
            // End output event code
        }
        if (phaseIs("sendFailed")) {
            // Output event code
            //ID:OUT:sendFailed
            //Add your own code
            output.add(outFailed, null);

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
        ResolutionSC model = new ResolutionSC();
        model.options = options;

        if (options.isDisableViewer()) { // Command line output only
            Simulation sim =
                new SimulationImpl("ResolutionSC Simulation", model, options);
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
            dirUri = ResolutionSC.class.getResource(".").toURI();
            dir = new File(dirUri);
        } catch (URISyntaxException e) {
            e.printStackTrace();
            throw new RuntimeException(
                "Could not find Models directory. Invalid model URL: " +
                ResolutionSC.class.getResource(".").toString());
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
            "sendResolveIssue1", "waitforIssueResolved", "sendComplete",
            "waitforStart_Exc", "sendResolveIssue2", "waitforIssueNotResolved",
            "sendFailed", "passive"
        };
    }
}
