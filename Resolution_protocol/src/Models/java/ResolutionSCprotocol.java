package Models.java;
import com.ms4systems.devs.core.model.impl.CoupledModelImpl;
import com.ms4systems.devs.core.message.Port;
import com.ms4systems.devs.core.simulation.Simulation;
import com.ms4systems.devs.helpers.impl.SimulationOptionsImpl;
import com.ms4systems.devs.simviewer.standalone.SimViewer;
import java.io.Serializable;
import com.ms4systems.devs.extensions.StateVariableBased;
import com.ms4systems.devs.core.model.AtomicModel;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.TreeSet;

public class ResolutionSCprotocol extends CoupledModelImpl implements StateVariableBased{ 
	private static final long serialVersionUID = 1L;
	protected SimulationOptionsImpl options = new SimulationOptionsImpl();
	
	public ResolutionSCprotocol(){
		this("ResolutionSCprotocol");
	}
	public ResolutionSCprotocol(String nm) {
		super(nm);
		make();
	}
	public void make(){

		ParticipatingEntity1 ParticipatingEntity1 = new ParticipatingEntity1();
		addChildModel(ParticipatingEntity1);
		ParticipatingEntity2 ParticipatingEntity2 = new ParticipatingEntity2();
		addChildModel(ParticipatingEntity2);
		GeneralSC2 GeneralSC2 = new GeneralSC2();
		addChildModel(GeneralSC2);
		ResolutionSC ResolutionSC = new ResolutionSC();
		addChildModel(ResolutionSC);
		GeneralSC1 GeneralSC1 = new GeneralSC1();
		addChildModel(GeneralSC1);
		addCoupling(ResolutionSC.outResolveIssue1,ParticipatingEntity1.inResolveIssue1);
		addCoupling(ParticipatingEntity1.outIssueResolved,ResolutionSC.inIssueResolved);
		addCoupling(ParticipatingEntity2.outOkay,ParticipatingEntity1.inOkay);
		addCoupling(GeneralSC1.outStart_Exc,ResolutionSC.inStart_Exc);
		addCoupling(ResolutionSC.outResolveIssue1,ParticipatingEntity2.inResolveIssue1);
		addCoupling(GeneralSC2.outStart_Exc,ResolutionSC.inStart_Exc);
		addCoupling(ResolutionSC.outComplete,GeneralSC1.inComplete);
		addCoupling(ResolutionSC.outResolveIssue2,ParticipatingEntity2.inResolveIssue2);
		addCoupling(ParticipatingEntity1.outRespond,ParticipatingEntity2.inRespond);
		addCoupling(ParticipatingEntity1.outIssueNotResolved,ResolutionSC.inIssueNotResolved);
		addCoupling(ResolutionSC.outResolveIssue2,ParticipatingEntity1.inResolveIssue2);
		addCoupling(ResolutionSC.outFailed,GeneralSC2.inFailed);

	}
    @Override
    public String[] getStateVariableNames() {
        ArrayList<String> lst = new ArrayList<String>();
        for (AtomicModel child : getChildren())
            if (child instanceof StateVariableBased)
                for (String childVar : ((StateVariableBased) child)
                        .getStateVariableNames())
                    lst.add(child.getName() + "." + childVar);
        return lst.toArray(new String[0]);
    }

    @Override
    public Object[] getStateVariableValues() {
        ArrayList<Object> lst = new ArrayList<Object>();
        for (AtomicModel child : getChildren())
            if (child instanceof StateVariableBased)
                for (Object childVar : ((StateVariableBased) child)
                        .getStateVariableValues())
                    lst.add(childVar);
        return lst.toArray();
    }

    @Override
    public Class<?>[] getStateVariableTypes() {
        ArrayList<Class<?>> lst = new ArrayList<Class<?>>();
        for (AtomicModel child : getChildren())
            if (child instanceof StateVariableBased)
                for (Class<?> childVar : ((StateVariableBased) child)
                        .getStateVariableTypes())
                    lst.add(childVar);
        return lst.toArray(new Class<?>[0]);
    }

    @Override
    public void setStateVariableValue(int index, Object value) {
        int i = 0;
        for (AtomicModel child : getChildren())
            if (child instanceof StateVariableBased)
                for (int childIndex = 0; childIndex < ((StateVariableBased) child)
                        .getStateVariableNames().length; childIndex++) {
                    if (i == index) {
                        ((StateVariableBased) child).setStateVariableValue(
                                childIndex, value);
                        return;
                    }
                    i++;
                }
    }
    
	public static void main(String[] args){
		SimulationOptionsImpl options = new SimulationOptionsImpl(args, true);
		// Uncomment the following line to disable SimViewer for this model
		// options.setDisableViewer(true);
		// Uncomment the following line to disable plotting for this model
		// options.setDisablePlotting(true);

		// Uncomment the following line to disable logging for this model
		// options.setDisableLogging(true);

		ResolutionSCprotocol model = new ResolutionSCprotocol();
		model.options = options;
		if(options.isDisableViewer()){ // Command Line output only
			Simulation sim = new com.ms4systems.devs.core.simulation.impl.SimulationImpl("ResolutionSCprotocol Simulation",model,options);
			sim.startSimulation(0);
			sim.simulateIterations(Long.MAX_VALUE);
		}else { //Use SimViewer
			SimViewer viewer = new SimViewer();
			viewer.open(model,options);
		}
	}
}