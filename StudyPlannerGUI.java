// David Fakinlede
//80% complete, still no AI integration and it has been changed to a regular study planner. I would want to change it later 
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;

public class StudyPlannerGUI
{
  // GUI Studd to make sure it is neat
  private static JFrame frame;
  private static JPanel panelLogin, panelTimeInput, panelTaskInput, panelSummary;
  private static CardLayout layout;
  private static Container container;
  
  // Password, if I have time make it so users can create their own password
  private static String sPassword = "pass123";
  private static ArrayList<String> sTimes = new ArrayList<String>();
  private static ArrayList<String> sTasks = new ArrayList<String>();
  private static HashMap<String, String> mapSchedule = new HashMap<String, String>();
  
  public static void main(String[] args)
  {
    fvBuildGUI();
    return;
  }
  
  public static void fvBuildGUI()
  {
    frame = new JFrame("Study Planner");
    layout = new CardLayout();
    container = frame.getContentPane();
    container.setLayout(layout);
    
    fvCreateLoginPanel();
    fvCreateTimeInputPanel();
    fvCreateTaskInputPanel();
    fvCreateSummaryPanel();
    
    frame.setSize(400, 300);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setVisible(true);
    
    return;
  }
  
  public static void fvCreateLoginPanel()
  {
    panelLogin = new JPanel();
    panelLogin.setLayout(new GridLayout(3, 1));
    
    JLabel lblPrompt = new JLabel("Enter your password:");
    JPasswordField pfPassword = new JPasswordField();
    JButton btnLogin = new JButton("Login");
    
    panelLogin.add(lblPrompt);
    panelLogin.add(pfPassword);
    panelLogin.add(btnLogin);
    
    btnLogin.addActionListener(new ActionListener()
                                 {
      public void actionPerformed(ActionEvent e)
      {
        String sInput = new String(pfPassword.getPassword());
        
        if (sInput.equals(sPassword))
        {
          layout.next(container);
        }
        else
        {
          JOptionPane.showMessageDialog(frame, "Incorrect password.");
        }
      }
    });
    
    container.add(panelLogin, "Login");
    
    return;
  }
  
  public static void fvCreateTimeInputPanel()
  {
    panelTimeInput = new JPanel();
    panelTimeInput.setLayout(new GridLayout(5, 1));
    
    JComboBox<String> cbDay = new JComboBox<String>(new String[]{"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"});
    JTextField tfTime = new JTextField();
    JButton btnAddTime = new JButton("Add Time Block");
    JButton btnDone = new JButton("Done");
    
    panelTimeInput.add(new JLabel("Select day:"));
    panelTimeInput.add(cbDay);
    panelTimeInput.add(new JLabel("Enter time block (e.g., 2-4PM):"));
    panelTimeInput.add(tfTime);
    panelTimeInput.add(btnAddTime);
    panelTimeInput.add(btnDone);
    
    btnAddTime.addActionListener(new ActionListener()
                                   {
      public void actionPerformed(ActionEvent e)
      {
        String sDay = (String) cbDay.getSelectedItem();
        String sBlock = tfTime.getText().trim();
        
        if (fbIsValidTimeFormat(sBlock))
        {
          sTimes.add(sDay + " " + sBlock);
          tfTime.setText("");
        }
        else
        {
          JOptionPane.showMessageDialog(frame, "Invalid time format. Try again.");
        }
      }
    });
    
    btnDone.addActionListener(new ActionListener()
                                {
      public void actionPerformed(ActionEvent e)
      {
        if (sTimes.size() == 0)
        {
          JOptionPane.showMessageDialog(frame, "Please add at least one time block.");
        }
        else
        {
          layout.next(container);
        }
      }
    });
    
    container.add(panelTimeInput, "TimeInput");
    
    return;
  }
  
  public static void fvCreateTaskInputPanel()
  {
    panelTaskInput = new JPanel();
    panelTaskInput.setLayout(new GridLayout(4, 1));
    
    JTextField tfTask = new JTextField();
    JButton btnAddTask = new JButton("Add Task");
    JButton btnDoneTasks = new JButton("Done");
    
    panelTaskInput.add(new JLabel("Enter a task (e.g., Study Math):"));
    panelTaskInput.add(tfTask);
    panelTaskInput.add(btnAddTask);
    panelTaskInput.add(btnDoneTasks);
    
    btnAddTask.addActionListener(new ActionListener()
                                   {
      public void actionPerformed(ActionEvent e)
      {
        String sInput = tfTask.getText().trim();
        
        if (sInput.length() == 0)
        {
          JOptionPane.showMessageDialog(frame, "Task cannot be empty.");
        }
        else
        {
          sTasks.add(sInput);
          tfTask.setText("");
        }
      }
    });
    
    btnDoneTasks.addActionListener(new ActionListener()
                                     {
      public void actionPerformed(ActionEvent e)
      {
        if (sTasks.size() == 0)
        {
          JOptionPane.showMessageDialog(frame, "Please enter at least one task.");
        }
        else
        {
          fvGenerateSchedule();
          layout.next(container);
        }
      }
    });
    
    container.add(panelTaskInput, "TaskInput");
    
    return;
  }
  
  public static void fvCreateSummaryPanel()
  {
    panelSummary = new JPanel();
    panelSummary.setLayout(new BorderLayout());
    
    JTextArea taSummary = new JTextArea();
    JButton btnSave = new JButton("Save and Exit");
    
    StringBuilder sb = new StringBuilder();
    taSummary.setEditable(false);
    
    for (String sTask : sTasks)
    {
      if (mapSchedule.containsKey(sTask))
      {
        sb.append(sTask + " → " + mapSchedule.get(sTask) + "\n");
      }
    }
    
    taSummary.setText(sb.toString());
    
    btnSave.addActionListener(new ActionListener()
                                {
      public void actionPerformed(ActionEvent e)
      {
        fvSaveToFile();
        JOptionPane.showMessageDialog(frame, "Schedule saved. Goodbye!");
        System.exit(0);
      }
    });
    
    panelSummary.add(new JScrollPane(taSummary), BorderLayout.CENTER);
    panelSummary.add(btnSave, BorderLayout.SOUTH);
    
    container.add(panelSummary, "Summary");
    
    return;
  }
  
  public static boolean fbIsValidTimeFormat(String s)
  {
    return s.matches(".*\\d.*");
  }
  
  public static void fvGenerateSchedule()
  {
    int iIndex;
    
    for (iIndex = 0; iIndex < sTasks.size() && iIndex < sTimes.size(); iIndex = iIndex + 1)
    {
      mapSchedule.put(sTasks.get(iIndex), sTimes.get(iIndex));
    }
    
    return;
  }
  
 public static void fvSaveToFile()
{
    JFileChooser fileChooser;
    PrintWriter output;
    File selectedFile;
    int iResult;

    fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Choose where to save your schedule");
    fileChooser.setSelectedFile(new File("schedule_gui.txt"));

    iResult = fileChooser.showSaveDialog(null);

    if (iResult == JFileChooser.APPROVE_OPTION)
    {
        selectedFile = fileChooser.getSelectedFile();

        try
        {
            output = new PrintWriter(selectedFile);

            for (String sTask : mapSchedule.keySet())
            {
                output.println(sTask + " :: " + mapSchedule.get(sTask));
            }

            output.close();
            JOptionPane.showMessageDialog(frame, "Schedule saved to: " + selectedFile.getAbsolutePath());
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(frame, "Error saving file: " + e.getMessage());
        }
    }
    else
    {
        JOptionPane.showMessageDialog(frame, "Save cancelled.");
    }

    return;
}
  
  
  public static String fvEncrypt(String s)
  {
    return new StringBuilder(s).reverse().toString();
  }
}
