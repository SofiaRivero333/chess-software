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
        RoomRepository repository = new InMemoryRoomRepository();

        CreateRoomUseCase createRoom = new CreateRoomService(repository);
        JoinRoomUseCase joinRoom = new JoinRoomService(repository);
        MakeMoveUseCase makeMove = new MakeMoveService(repository);
        GetRoomUseCase getRoom = new GetRoomService(repository);

        User white = new User("u1", "Sofia");
        User black = new User("u2", "Ana");

        String code = createRoom.createRoom(white);
        joinRoom.joinRoom(code, black);

        makeMove.makeMove(code, white,
                new Move(Square.at("e2"), Square.at("e4")));

        makeMove.makeMove(code, black,
                new Move(Square.at("e7"), Square.at("e5")));

        Room room = getRoom.getRoom(code);

        System.out.println("Sala: " + room.code());
        System.out.println("Blancas: " + room.white().name());
        System.out.println("Negras: " + room.black().name());
        System.out.println("Turno: " + room.turn());
        System.out.println("Movimientos: " + room.moves().size());
        System.out.println("Pieza en e4: " + room.board().pieceAt("e4"));
    }
}