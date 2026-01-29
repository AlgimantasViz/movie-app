package lt.techin.movie.service;

import lombok.RequiredArgsConstructor;
import lt.techin.movie.entity.Category;
import lt.techin.movie.dto.CategoryRequest;
import lt.techin.movie.dto.CategoryResponse;
import lt.techin.movie.repo.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepo;

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepo.findAll()
                .stream()
                .map(c -> new CategoryResponse(c.getId(), c.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        Category c = categoryRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found: " + id));
        return new CategoryResponse(c.getId(), c.getName());
    }

    @Transactional
    public CategoryResponse create(CategoryRequest req) {
        String name = req.name().trim();

        if (categoryRepo.existsByNameIgnoreCase(name)) {
            throw new BadRequestException("Category already exists: " + name);
        }

        Category saved = categoryRepo.save(Category.builder().name(name).build());
        return new CategoryResponse(saved.getId(), saved.getName());
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest req) {
        Category existing = categoryRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found: " + id));

        String newName = req.name().trim();


        categoryRepo.findByNameIgnoreCase(newName).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new BadRequestException("Category already exists: " + newName);
            }
        });

        existing.setName(newName);
        Category saved = categoryRepo.save(existing);

        return new CategoryResponse(saved.getId(), saved.getName());
    }

    @Transactional
    public void delete(Long id) {
        if (!categoryRepo.existsById(id)) {
            throw new NotFoundException("Category not found: " + id);
        }
        categoryRepo.deleteById(id);
    }
}
