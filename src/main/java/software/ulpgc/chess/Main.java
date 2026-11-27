package software.ulpgc.chess;

import software.ulpgc.chess.adapter.out.InMemoryRoomRepository;
import software.ulpgc.chess.application.port.in.CreateRoomUseCase;
import software.ulpgc.chess.application.port.in.GetRoomUseCase;
import software.ulpgc.chess.application.port.in.JoinRoomUseCase;
import software.ulpgc.chess.application.port.in.MakeMoveUseCase;
import software.ulpgc.chess.application.port.out.RoomRepository;
import software.ulpgc.chess.application.service.CreateRoomService;
import software.ulpgc.chess.application.service.GetRoomService;
import software.ulpgc.chess.application.service.JoinRoomService;
import software.ulpgc.chess.application.service.MakeMoveService;
import software.ulpgc.chess.domain.model.Move;
import software.ulpgc.chess.domain.model.Room;
import software.ulpgc.chess.domain.model.Square;
import software.ulpgc.chess.domain.model.User;

public class Main {

    public static void main(String[] args) {
    }
}