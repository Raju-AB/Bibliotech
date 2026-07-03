package com.infosys.library_management.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.infosys.library_management.dto.Book;
import com.infosys.library_management.repository.BookRepository;


@Repository
public class BookDao {
	@Autowired
	BookRepository bookRepository;
	
	public String InsertData(Book book) {
		bookRepository.save(book);
		
		return "Data Inserted Successfully";
	}
	public Optional<Book> fetchById(int id) {
		return bookRepository.findById(id);
	}
	public List<Book> fetchAll() {
		return bookRepository.findAll();
	}
	public String deleteById(int id) {
		bookRepository.deleteById(id);
		return "Data Deleted Successfully";
	}
	public String deleteAll() {
		bookRepository.deleteAll();
		return "All Data Deleted Successfully";
	}
	

}
