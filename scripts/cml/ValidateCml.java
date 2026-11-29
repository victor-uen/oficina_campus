import java.io.File;
import org.contextmapper.dsl.standalone.ContextMapperStandaloneSetup;
import org.eclipse.xtext.validation.CheckMode;
import org.eclipse.xtext.util.CancelIndicator;
public class ValidateCml {
 public static void main(String[] args) throws Exception {
  var api = ContextMapperStandaloneSetup.getStandaloneAPI();
  int errors=0;
  for(String path:args) {
   var resource=api.loadCML(new File(path));
   var issues=resource.getXtextResource().getResourceServiceProvider().getResourceValidator().validate(resource,CheckMode.ALL,CancelIndicator.NullImpl);
   for(var issue:issues) {System.out.println(path+":"+issue.getLineNumber()+": "+issue.getSeverity()+" "+issue.getMessage());if(issue.getSeverity().toString().equals("ERROR")) errors++;}
   System.out.println(path+": validated");
  }
  if(errors>0) System.exit(1);
 }
}
