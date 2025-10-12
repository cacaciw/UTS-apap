package id.ac.ui.cs.eaap.lab.service;


import id.ac.ui.cs.eaap.lab.model.FacultyCase;
import id.ac.ui.cs.eaap.lab.model.IssueModel;
import id.ac.ui.cs.eaap.lab.model.RoomModel;
import id.ac.ui.cs.eaap.lab.repository.IssueModelDb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class IssueService {

    //@Autowired
    IssueModelDb issueModelDb;

    //@Autowired
    ListService listService;

    public IssueService(IssueModelDb issueModelDb, ListService listService){
        this.issueModelDb = issueModelDb;
        this.listService = listService;
    }

    public List<IssueModel> findAll() {
        return issueModelDb.findAll();
    }

    public void add(IssueModel issueModel) {
        issueModelDb.save(issueModel);
    }

    public void update(IssueModel issueModel) {
        IssueModel issueUpdate = getById(issueModel.getIssueId());
        issueUpdate.setStatus(issueModel.getStatus());
        issueModelDb.save(issueUpdate);
    }

    public IssueModel getById(long id) {
        return issueModelDb.findByIssueId(id);
    }

    public List<IssueModel> getIssuesByRoom(RoomModel roomModel){
        return issueModelDb.findByRoomModel(roomModel);
    }

    public List<IssueModel> getActiveIssues(){
        List<IssueModel> activeIssues = new ArrayList<>();
        for (IssueModel issue : findAll()){
            
            if (issue.getStatus().equals("new") 
            || issue.getStatus().equals("in progress"))
            activeIssues.add(issue);
        }
        return activeIssues;
    }

    public List<FacultyCase> countFacultyCases(){
        List<String> fakultasList = listService.getFakultasOptionsList();
        List<FacultyCase> cases = new ArrayList<>();
        
        for (String fakultas : fakultasList){
            long jumlahCase = countCases(fakultas);
            if (jumlahCase > 0) {
                FacultyCase facultyCase = new FacultyCase();
                facultyCase.setFaculty(fakultas);
                facultyCase.setCases(countCases(fakultas));
                cases.add(facultyCase);
            }
        }
        
        return cases;
    }

    public long countCases(String faculty) {
        List<IssueModel> activeIssues = getActiveIssues();
        long count = 0;

        for (IssueModel issues : activeIssues) {
            if (issues.getRoomModel().getFaculty().equals(faculty)) {
                count++;
            }
        }
        return count;
    }

}

