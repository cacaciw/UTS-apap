package id.ac.ui.cs.eaap.lab.service;

import id.ac.ui.cs.eaap.lab.model.FacultyCase;
import id.ac.ui.cs.eaap.lab.model.IssueModel;
import id.ac.ui.cs.eaap.lab.model.RoomModel;
import id.ac.ui.cs.eaap.lab.repository.IssueModelDb;
import id.ac.ui.cs.eaap.lab.service.IssueService;
import id.ac.ui.cs.eaap.lab.service.ListService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class IssueServiceTest {

    @Mock
    private IssueModelDb issueModelDb;

    @Mock
    private ListService listService;

    @InjectMocks
    private IssueService issueService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCountFacultyCases() {
        // Mock data for faculties
        List<String> fakultasList = List.of("FASILKOM", "FT", "FIB");
        when(listService.getFakultasOptionsList()).thenReturn(fakultasList);

        // Mock data for active issues
        RoomModel room1 = new RoomModel();
        room1.setFaculty("FASILKOM");

        RoomModel room2 = new RoomModel();
        room2.setFaculty("FT");

        IssueModel issue1 = new IssueModel();
        issue1.setStatus("new");
        issue1.setRoomModel(room1);

        IssueModel issue2 = new IssueModel();
        issue2.setStatus("in progress");
        issue2.setRoomModel(room2);

        IssueModel issue3 = new IssueModel();
        issue3.setStatus("new");
        issue3.setRoomModel(room1);

        List<IssueModel> issueList = List.of(issue1, issue2, issue3);
        when(issueModelDb.findAll()).thenReturn(issueList);

        // Call the method under test
        List<FacultyCase> result = issueService.countFacultyCases();

        // Assert the result
        assertEquals(2, result.size());  // Only two faculties have cases: FASILKOM and FT

        // Assert the number of cases for each faculty
        FacultyCase fasilkomCase = result.get(0);
        assertEquals("FASILKOM", fasilkomCase.getFaculty());
        assertEquals(2, fasilkomCase.getCases());

        FacultyCase ftCase = result.get(1);
        assertEquals("FT", ftCase.getFaculty());
        assertEquals(1, ftCase.getCases());
    }
}
