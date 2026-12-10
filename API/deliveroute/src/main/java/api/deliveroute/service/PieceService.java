package api.deliveroute.service;

import api.deliveroute.model.Piece;
import api.deliveroute.repository.PieceRepository;
import api.deliveroute.request.PieceRequest;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PieceService {
    private final PieceRepository pieceRepository;

    // Spring injecte automatiquement le repository ici
    public PieceService(PieceRepository pieceRepository) {
        this.pieceRepository = pieceRepository;
    }

    // Récupérer tous les pieces de MongoDB
    public List<Piece> getPieces() {
        return pieceRepository.findAll();
    }

    // Récupérer un client par son ID unique
    public Optional<Piece> getPiece(String id) {
        return pieceRepository.findById(id);
    }

    // Mettre à jour un client existant
    public Piece updateClient(String id, PieceRequest pieceRequest) {
        return pieceRepository.findById(id).map(piece -> {
            piece.setDesignation(pieceRequest.designation());
            piece.setPoids(pieceRequest.poids());
            return pieceRepository.save(piece);
        }).orElseThrow(() -> new RuntimeException("Piece non trouvé avec l'id : " + id));
    }
}
