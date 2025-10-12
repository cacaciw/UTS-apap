package id.ac.ui.cs.eaap.lab.service;


import id.ac.ui.cs.eaap.lab.model.RoomModel;
import id.ac.ui.cs.eaap.lab.repository.RoomModelDb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {
    
    //@Autowired
    RoomModelDb roomModelDb;

    public RoomService(RoomModelDb roomModelDb){
        this.roomModelDb = roomModelDb;
    }

    public List<RoomModel> findAll() {
        return roomModelDb.findAll();
    }

    public RoomModel getRoomById(Long id) {
        return roomModelDb.findByRoomId(id);
    }

    public void add(RoomModel roomModel) {
        roomModelDb.save(roomModel);
    }

    public void update(RoomModel roomModel) {
    }

    public List<RoomModel> searchByName(String name) {
        return roomModelDb.findByRoomNameContainingIgnoreCase(name);
    }
}

