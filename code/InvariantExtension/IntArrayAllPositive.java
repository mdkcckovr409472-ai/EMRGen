package daikon.inv.unary.sequence;

import daikon.*;
import daikon.Quantify.QuantFlags;
import daikon.inv.*;
import daikon.inv.binary.twoSequence.*;
import daikon.suppress.*;
import java.util.Arrays;
import java.util.Iterator;
import java.util.logging.Logger;
import org.checkerframework.checker.interning.qual.Interned;
import org.checkerframework.checker.lock.qual.GuardSatisfied;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.dataflow.qual.Pure;
import org.checkerframework.dataflow.qual.SideEffectFree;
import org.plumelib.util.Intern;
import typequals.prototype.qual.NonPrototype;
import typequals.prototype.qual.Prototype;

public class IntArrayAllPositive extends SingleScalarSequence {
    static final long serialVersionUID = 20230524L;

    public static final Logger debug = Logger.getLogger(IntArrayAllPositive.class.getName());

    public static boolean dkconfig_enabled = Invariant.invariantEnabledDefault;

    @Prototype
    IntArrayAllPositive() {
        super();
    }

    protected IntArrayAllPositive(PptSlice slice) {
        super(slice);
        assert slice != null;
        assert var().rep_type == ProglangType.INT_ARRAY : "Invariant " + getClass().getSimpleName() + " applied to non-int-array " + var().rep_type;
    }

    private static @Prototype IntArrayAllPositive proto = new @Prototype IntArrayAllPositive();

    public static @Prototype IntArrayAllPositive get_proto() {
        return proto;
    }

    @Override
    public boolean enabled() {
        return dkconfig_enabled;
    }

    @Override
    public boolean instantiate_ok(VarInfo[] vis) {
        if (!super.instantiate_ok(vis)) {
            return false;
        }
        VarInfo v = vis[0];
        if (v.file_rep_type != ProglangType.INT_ARRAY) {
            return false;
        }
        ProglangType elt_type = v.file_rep_type.elementType();
        if (!elt_type.baseIsIntegral()) {
            return false;
        }
        return true;
    }

    @Override
    public IntArrayAllPositive instantiate_dyn(@Prototype IntArrayAllPositive this, PptSlice slice) {
        return new IntArrayAllPositive(slice);
    }

    @Override
    public String repr(@GuardSatisfied IntArrayAllPositive this) {
        return "IntArrayAllPositive " + varNames() + ": falsified=" + falsified;
    }

    @SideEffectFree
    @Override
    public String format_using(@GuardSatisfied IntArrayAllPositive this, OutputFormat format) {
        String varName = var().name_using(format);

        if (format.isJavaFamily()) {
            if (format == OutputFormat.ESCJAVA || format == OutputFormat.JML) {
                return "(\\forall int __i; 0 <= __i && __i < " + varName + ".length; "
                        + varName + "[__i] > 0)";
            } else {
                return varName + " != null && java.util.Arrays.stream(" + varName + ").allMatch(x -> x > 0)";
            }
        }

        if (format == OutputFormat.DAIKON) {
            return varName + ".allElements > 0";
        }

        if (format == OutputFormat.SIMPLIFY) {
            String simplifyVarName = var().simplifyFixup(varName);
            String[] form = VarInfo.simplify_quantify(QuantFlags.include_index(), var());
            return form[0] + "(> " + form[1] + " 0)" + form[3];
        }

        if (format == OutputFormat.CSHARPCONTRACT) {
            String[] split = var().csharp_array_split();
            return "Contract.ForAll(" + split[0] + ", x => x > 0)";
        }

        return format_unimplemented(format);
    }

    @Pure
    @Override
    public boolean isSameFormula(Invariant other) {
        return true;
    }

    @Override
    public InvariantStatus check_modified(long[] a, int count) {
        if (a.length == 0) {
            return InvariantStatus.NO_CHANGE;
        }

        for (int i = 0; i < a.length; i++) {
            if (!(a[i] > 0)) {
                if (logOn()) {
                    log("Falsified by element " + a[i] + " at index " + i + " in array " + Arrays.toString(a));
                }
                return InvariantStatus.FALSIFIED;
            }
        }
        return InvariantStatus.NO_CHANGE;
    }

    @Override
    public InvariantStatus add_modified(long[] a, int count) {
        if (logDetail()) {
            log("Entered add_modified: ppt.num_values()==" + ppt.num_values() + ", sample==" + Arrays.toString(a));
        }
        InvariantStatus stat = check_modified(a, count);
        if (logDetail()) {
            log("Exiting add_modified status = " + stat);
        }
        return stat;
    }

    @Override
    protected double computeConfidence() {
        VarInfo vi = ppt.var_infos[0];
        ValueSet vs = vi.get_value_set();

        if (vs instanceof ValueSet.ValueSetScalarArray && ((ValueSet.ValueSetScalarArray) vs).elem_cnt() == 0
                && ppt.num_samples() > 0) {
        } else if (vs instanceof ValueSet.ValueSetScalarArray && ((ValueSet.ValueSetScalarArray) vs).elem_cnt() == 0) {
            return Invariant.CONFIDENCE_UNJUSTIFIED;
        }


        int num_values = ppt.num_values();
        if (num_values == 0) {
            return Invariant.CONFIDENCE_UNJUSTIFIED;
        }
        return 1 - Math.pow(.5, num_values);
    }

    @Pure
    @Override
    public @Nullable DiscardInfo isObviousDynamically(VarInfo[] vis) {
        return super.isObviousDynamically(vis);
    }
}